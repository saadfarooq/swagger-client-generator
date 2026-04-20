package generator

import com.squareup.kotlinpoet.*
import com.squareup.kotlinpoet.ParameterizedTypeName.Companion.parameterizedBy
import kotlinx.serialization.SerialName
import java.time.ZonedDateTime

class RetrofitGenerator {
    
    fun generateRetrofitApi(
        apiName: String,
        packageName: String,
        operations: List<ApiOperation>
    ): FileSpec {
        val apiInterfaceBuilder = TypeSpec.interfaceBuilder("${apiName}RetrofitApi")
        
        operations.forEach { operation ->
            apiInterfaceBuilder.addFunction(createRetrofitFunction(operation, packageName))
        }
        
        // Collect all model types used in operations for imports
        val modelTypes = mutableSetOf<String>()
        operations.forEach { operation ->
            operation.responseType?.let { type ->
                extractModelTypes(type).forEach { modelTypes.add(it) }
            }
            operation.requestBody?.typeName?.let { type ->
                extractModelTypes(type).forEach { modelTypes.add(it) }
            }
        }
        
        val fileBuilder = FileSpec.builder(packageName, "${apiName}RetrofitApi")
            .addType(apiInterfaceBuilder.build())
            .addImport("retrofit2", "Response")
            .addImport("retrofit2.http", "Body", "DELETE", "GET", "PATCH", "POST", "Path")
        
        // Model types are now properly package-qualified, so KotlinPoet handles imports automatically
        
        return fileBuilder.build()
    }
    
    private fun extractModelTypes(type: String): Set<String> {
        val modelTypes = mutableSetOf<String>()
        
        // Handle generic types like List<ModelName>
        if (type.contains("<") && type.contains(">")) {
            val innerType = type.substringAfter("<").substringBefore(">")
            if (innerType.isNotEmpty() && !isPrimitiveType(innerType)) {
                modelTypes.add(innerType)
            }
        } else if (!isPrimitiveType(type)) {
            modelTypes.add(type)
        }
        
        return modelTypes
    }
    
    private fun isPrimitiveType(type: String): Boolean {
        return when (type.lowercase()) {
            "string", "boolean", "int", "integer", "long", "float", "double", "unit" -> true
            else -> false
        }
    }
    
    private fun createRetrofitFunction(operation: ApiOperation, packageName: String): FunSpec {
        val builder = FunSpec.builder(operation.functionName)
            .addModifiers(KModifier.ABSTRACT, KModifier.SUSPEND)
        
        // Build comprehensive KDoc
        val kdocBuilder = StringBuilder()
        if (!operation.documentation.isNullOrEmpty()) {
            kdocBuilder.append(operation.documentation)
        }
        
        // Add HTTP method and path information
        kdocBuilder.append("\n\n")
        kdocBuilder.append("@${operation.httpMethod} ${operation.path}")
        
        if (kdocBuilder.isNotEmpty()) {
            builder.addKdoc(kdocBuilder.toString().replace("%", "%%"))
        }
        
        when (operation.httpMethod.uppercase()) {
            "GET" -> builder.addAnnotation(AnnotationSpec.builder(ClassName("retrofit2.http", "GET")).addMember("\"%L\"", operation.path).build())
            "POST" -> builder.addAnnotation(AnnotationSpec.builder(ClassName("retrofit2.http", "POST")).addMember("\"%L\"", operation.path).build())
            "PUT" -> builder.addAnnotation(AnnotationSpec.builder(ClassName("retrofit2.http", "PUT")).addMember("\"%L\"", operation.path).build())
            "PATCH" -> builder.addAnnotation(AnnotationSpec.builder(ClassName("retrofit2.http", "PATCH")).addMember("\"%L\"", operation.path).build())
            "DELETE" -> builder.addAnnotation(AnnotationSpec.builder(ClassName("retrofit2.http", "DELETE")).addMember("\"%L\"", operation.path).build())
        }
        
        operation.pathParameters.forEach { param ->
            builder.addParameter(
                ParameterSpec.builder(param.name, String::class)
                    .addAnnotation(
                        AnnotationSpec.builder(ClassName("retrofit2.http", "Path"))
                            .addMember("\"%L\"", param.apiName)
                            .build()
                    )
                    .build()
            )
        }
        
        operation.requestBody?.let { requestBody ->
            builder.addParameter(
                ParameterSpec.builder("body", parseTypeName(requestBody.typeName, packageName))
                    .addAnnotation(
                        AnnotationSpec.builder(ClassName("retrofit2.http", "Body")).build()
                    )
                    .build()
            )
        }
        
        val responseType = if (operation.responseType != null) {
            parseTypeName(operation.responseType, packageName)
        } else {
            Unit::class.asClassName()
        }
        
        val retrofitResponseType = ClassName("retrofit2", "Response")
            .parameterizedBy(responseType)
        
        builder.returns(retrofitResponseType)
        
        return builder.build()
    }
    
    private fun parseTypeName(typeString: String, packageName: String = ""): TypeName {
        return when {
            typeString.startsWith("List<") && typeString.endsWith(">") -> {
                val innerType = typeString.substring(5, typeString.length - 1)
                List::class.asClassName().parameterizedBy(parseTypeName(innerType, packageName))
            }
            typeString == "String" -> String::class.asClassName()
            typeString == "Int" -> Int::class.asClassName()  
            typeString == "Long" -> Long::class.asClassName()
            typeString == "Boolean" -> Boolean::class.asClassName()
            typeString == "Double" -> Double::class.asClassName()
            typeString == "Float" -> Float::class.asClassName()
            else -> {
                if (packageName.isNotEmpty()) {
                    ClassName("$packageName.model", typeString) // Custom model class in model package
                } else {
                    ClassName("", typeString) // Fallback for backwards compatibility
                }
            }
        }
    }
    
    fun generateDataClasses(
        models: List<DataModel>,
        packageName: String
    ): List<FileSpec> {
        return models.map { model ->
            if (model.isEnum) {
                // Generate enum class
                val enumBuilder = TypeSpec.enumBuilder(model.name)
                
                // Add class-level KDoc if description is available
                if (!model.description.isNullOrEmpty()) {
                    enumBuilder.addKdoc(model.description.replace("%", "%%"))
                }
                
                // Add enum constants
                model.enumValues.forEach { value ->
                    // Sanitize enum constant name: replace non-alphanumeric chars with _, collapse multiple _
                    val constantName = value
                        .uppercase()
                        .replace(Regex("[^A-Z0-9]"), "_")
                        .replace(Regex("_+"), "_")
                        .trim('_')

                    val anonymousClassBuilder = TypeSpec.anonymousClassBuilder()
                        .addSuperclassConstructorParameter("\"%L\"", value)

                    // Add @SerialName if the constant name differs from the original value
                    if (constantName != value) {
                        anonymousClassBuilder.addAnnotation(
                            AnnotationSpec.builder(SerialName::class)
                                .addMember("\"%L\"", value)
                                .build()
                        )
                    }

                    enumBuilder.addEnumConstant(constantName, anonymousClassBuilder.build())
                }
                
                // Add primary constructor with value parameter
                enumBuilder.primaryConstructor(
                    FunSpec.constructorBuilder()
                        .addParameter("value", String::class)
                        .build()
                )
                
                // Add value property
                enumBuilder.addProperty(
                    PropertySpec.builder("value", String::class)
                        .initializer("value")
                        .build()
                )
                
                FileSpec.builder("$packageName.model", model.name)
                    .addType(enumBuilder.build())
                    .build()
            } else {
                // Generate regular data class
                val classBuilder = TypeSpec.classBuilder(model.name)
                    .addModifiers(KModifier.DATA)
                
                // Add class-level KDoc if description is available
                if (!model.description.isNullOrEmpty()) {
                    classBuilder.addKdoc(model.description.replace("%", "%%"))
                }
                
                val constructorBuilder = FunSpec.constructorBuilder()
                
                model.properties.forEach { property ->
                    val propertyType = mapToKotlinType(property.type, packageName)
                    val isNullable = property.required != true

                    val finalType = if (isNullable) {
                        propertyType.copy(nullable = true)
                    } else {
                        propertyType
                    }
                    
                    val paramBuilder = ParameterSpec.builder(property.name, finalType)
                    if (isNullable) {
                        paramBuilder.defaultValue("null")
                    } else if (property.type == "array") {
                        paramBuilder.defaultValue("emptyList()")
                    }
                    
                    constructorBuilder.addParameter(paramBuilder.build())
                    
                    val propertyBuilder = PropertySpec.builder(property.name, finalType)
                        .initializer(property.name)
                    
                    // Add property KDoc if description is available
                    if (!property.description.isNullOrEmpty()) {
                        propertyBuilder.addKdoc(property.description.replace("%", "%%"))
                    }
                    
                    classBuilder.addProperty(propertyBuilder.build())
                }
                
                classBuilder.primaryConstructor(constructorBuilder.build())
                
                FileSpec.builder("$packageName.model", model.name)
                    .addType(classBuilder.build())
                    .apply {
                        if (model.properties.any { it.type == "datetime" }) {
                            addImport("java.time", "ZonedDateTime")
                        }
                    }
                    .build()
            }
        }
    }
    
    private fun mapToKotlinType(type: String, packageName: String): TypeName {
        // Handle parameterized types first
        if (type.contains("<") && type.contains(">")) {
            return parseTypeName(type, packageName)
        }
        
        return when (type.lowercase()) {
            "string" -> String::class.asTypeName()
            "boolean" -> Boolean::class.asTypeName()
            "integer", "int" -> Int::class.asTypeName()
            "long" -> Long::class.asTypeName()
            "double" -> Double::class.asTypeName()
            "float" -> Float::class.asTypeName()
            "datetime", "zoneddatetime" -> ClassName("java.time", "ZonedDateTime")
            "array" -> ClassName("kotlin.collections", "List").parameterizedBy(STAR)
            else -> ClassName("$packageName.model", type) // Custom model class in model package
        }
    }
}

data class ApiOperation(
    val functionName: String,
    val httpMethod: String,
    val path: String,
    val pathParameters: List<PathParameter>,
    val requestBody: RequestBody?,
    val responseType: String?,
    val documentation: String?
)

data class PathParameter(
    val name: String,
    val apiName: String
)

data class RequestBody(
    val typeName: String
)

data class DataModel(
    val name: String,
    val properties: List<ModelProperty>,
    val description: String? = null,
    val isEnum: Boolean = false,
    val enumValues: List<String> = emptyList()
)

data class ModelProperty(
    val name: String,
    val type: String,
    val required: Boolean?,
    val description: String? = null
)

