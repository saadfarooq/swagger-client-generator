package generator

import io.outfoxx.swiftpoet.*
import java.io.File

class SwiftGeneratorSimple {
    
    fun generateSwiftAPI(
        apiName: String,
        packageName: String,
        operations: List<SwiftApiOperation>
    ): FileSpec {
        val protocolName = "${apiName}API"
        
        val protocolBuilder = TypeSpec.protocolBuilder(protocolName)
            .addModifiers(Modifier.PUBLIC)
        
        operations.forEach { operation ->
            val functionBuilder = FunctionSpec.abstractBuilder(operation.functionName)
            
            // Add parameters
            if (operation.queryParameter != null) {
                functionBuilder.addParameter("query", DeclaredTypeName.typeName(".${operation.queryParameter}"))
            } else {
                operation.parameters.forEach { param ->
                    functionBuilder.addParameter(param.name, mapSwiftType(param.type))
                }
            }
            
            // Add return type
            operation.returnType?.let { returnType ->
                functionBuilder.returns(mapSwiftType(returnType))
            }
            
            protocolBuilder.addFunction(functionBuilder.build())
        }
        
        return FileSpec.builder(protocolName)
            .addImport("Foundation")
            .addImport("MacroKit")
            .addType(protocolBuilder.build())
            .build()
    }
    
    private fun mapSwiftType(type: String): TypeName {
        return when {
            type.startsWith("[") && type.endsWith("]") -> {
                val innerType = type.substring(1, type.length - 1)
                DeclaredTypeName.typeName("Swift.Array").parameterizedBy(mapSwiftType(innerType))
            }
            type == "String" -> DeclaredTypeName.typeName("Swift.String")
            type == "Bool" -> DeclaredTypeName.typeName("Swift.Bool")  
            type == "Int" -> DeclaredTypeName.typeName("Swift.Int")
            type == "Double" -> DeclaredTypeName.typeName("Swift.Double")
            type == "Date" -> DeclaredTypeName.typeName("Foundation.Date")
            else -> DeclaredTypeName.typeName(".${type}")
        }
    }
    
    fun generateSwiftDataModel(
        model: SwiftDataModel,
        packageName: String
    ): FileSpec {
        val structBuilder = TypeSpec.structBuilder(model.name)
            .addModifiers(Modifier.PUBLIC)
        
        // Add properties
        model.properties.forEach { property ->
            val propertyType = if (property.isOptional) {
                mapSwiftType(property.type).makeOptional()
            } else {
                mapSwiftType(property.type)
            }
            
            structBuilder.addProperty(property.name, propertyType, Modifier.PUBLIC)
        }
        
        return FileSpec.builder(model.name)
            .addImport("Foundation")
            .addType(structBuilder.build())
            .build()
    }
    
    fun generateAllSwiftFiles(
        apiName: String,
        packageName: String,
        operations: List<SwiftApiOperation>,
        models: List<SwiftDataModel>,
        outputDir: File
    ) {
        // Create output directory
        outputDir.mkdirs()
        
        // Generate API protocol
        val apiSpec = generateSwiftAPI(apiName, packageName, operations)
        File(outputDir, "${apiName}API.swift").writeText(apiSpec.toString())
        
        // Generate data models
        models.forEach { model ->
            val modelSpec = generateSwiftDataModel(model, packageName)
            File(outputDir, "${model.name}.swift").writeText(modelSpec.toString())
        }
    }
}

data class SwiftApiOperation(
    val functionName: String,
    val className: String,
    val httpMethod: String,
    val path: String,
    val mockPath: String,
    val parameters: List<SwiftParameter>,
    val queryParameter: String?,
    val requestBodyType: String?,
    val returnType: String?,
    val responseType: String?,
    val documentation: String?
)

data class SwiftParameter(
    val name: String,
    val type: String
)

data class SwiftDataModel(
    val name: String,
    val properties: List<SwiftProperty>,
    val documentation: String?,
    val isDecodable: Boolean = true
)

data class SwiftProperty(
    val name: String,
    val type: String,
    val isOptional: Boolean = false,
    val defaultValue: String? = null
)