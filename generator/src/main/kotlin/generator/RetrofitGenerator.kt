package generator

import com.squareup.kotlinpoet.*
import com.squareup.kotlinpoet.ParameterizedTypeName.Companion.parameterizedBy
import java.time.ZonedDateTime

class RetrofitGenerator {
    
    fun generateRetrofitApi(
        apiName: String,
        packageName: String,
        operations: List<ApiOperation>
    ): FileSpec {
        val apiInterfaceBuilder = TypeSpec.interfaceBuilder("${apiName}RetrofitApi")
            .addModifiers(KModifier.INTERNAL)
        
        operations.forEach { operation ->
            apiInterfaceBuilder.addFunction(createRetrofitFunction(operation))
        }
        
        return FileSpec.builder(packageName, "${apiName}RetrofitApi")
            .addType(apiInterfaceBuilder.build())
            .addImport("retrofit2", "Response")
            .addImport("retrofit2.http", "Body", "DELETE", "GET", "PATCH", "POST", "Path")
            .build()
    }
    
    private fun createRetrofitFunction(operation: ApiOperation): FunSpec {
        val builder = FunSpec.builder(operation.functionName)
            .addModifiers(KModifier.ABSTRACT, KModifier.SUSPEND)
            .addKdoc(operation.documentation ?: "")
        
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
                ParameterSpec.builder("body", parseTypeName(requestBody.typeName))
                    .addAnnotation(
                        AnnotationSpec.builder(ClassName("retrofit2.http", "Body")).build()
                    )
                    .build()
            )
        }
        
        val responseType = if (operation.responseType != null) {
            parseTypeName(operation.responseType)
        } else {
            Unit::class.asClassName()
        }
        
        val retrofitResponseType = ClassName("retrofit2", "Response")
            .parameterizedBy(responseType)
        
        builder.returns(retrofitResponseType)
        
        return builder.build()
    }
    
    private fun parseTypeName(typeString: String): TypeName {
        println("🔍 Parsing type: '$typeString'")
        return when {
            typeString.startsWith("List<") && typeString.endsWith(">") -> {
                val innerType = typeString.substring(5, typeString.length - 1)
                println("  → List with inner type: '$innerType'")
                List::class.asClassName().parameterizedBy(parseTypeName(innerType))
            }
            typeString == "String" -> String::class.asClassName()
            typeString == "Int" -> Int::class.asClassName()  
            typeString == "Long" -> Long::class.asClassName()
            typeString == "Boolean" -> Boolean::class.asClassName()
            typeString == "Double" -> Double::class.asClassName()
            typeString == "Float" -> Float::class.asClassName()
            else -> {
                println("  → Custom class: '$typeString'")
                ClassName("", typeString) // Custom model class
            }
        }
    }
    
    fun generateDataClasses(
        models: List<DataModel>,
        packageName: String
    ): List<FileSpec> {
        return models.map { model ->
            val classBuilder = TypeSpec.classBuilder(model.name)
                .addModifiers(KModifier.INTERNAL, KModifier.DATA)
            
            val constructorBuilder = FunSpec.constructorBuilder()
            
            model.properties.forEach { property ->
                val propertyType = mapToKotlinType(property.type)
                val isNullable = property.required != true
                
                val finalType = if (isNullable && propertyType != String::class.asTypeName()) {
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
                
                classBuilder.addProperty(
                    PropertySpec.builder(property.name, finalType)
                        .initializer(property.name)
                        .build()
                )
            }
            
            classBuilder.primaryConstructor(constructorBuilder.build())
            
            FileSpec.builder(packageName, model.name)
                .addType(classBuilder.build())
                .apply {
                    if (model.properties.any { it.type == "datetime" }) {
                        addImport("java.time", "ZonedDateTime")
                    }
                }
                .build()
        }
    }
    
    private fun mapToKotlinType(type: String): TypeName {
        // Handle parameterized types first
        if (type.contains("<") && type.contains(">")) {
            return parseTypeName(type)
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
            else -> ClassName("", type) // Simple custom model class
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
    val properties: List<ModelProperty>
)

data class ModelProperty(
    val name: String,
    val type: String,
    val required: Boolean?
)

