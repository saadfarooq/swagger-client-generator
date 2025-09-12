import generator.*
import io.github.nomisrev.openapi.OpenAPI
import io.github.nomisrev.openapi.models
import io.github.nomisrev.openapi.routes
import java.io.File

fun main() {
    println("Testing Retrofit and Swift Generators...")
    
    // Test existing OpenAPI parsing
    testExistingOpenAPI()
    
    // Test Retrofit Generator
    testRetrofitGenerator()
    
    // Test Swift Generator
    testSwiftGenerator()
    
    println("Generation completed! Check output directory for generated files.")
}

fun testExistingOpenAPI() {
  val yamlFile = File("/Users/sfarooq/Projects/OpenAPI-kt/playground/schemas/Life360 Profile API 1.0.0.yaml")
  val openApi = OpenAPI.fromYaml(yamlFile.readText())

  val models = openApi.models()
  val routes = openApi.routes()

  println("Found ${models.size} models and ${routes.size} routes in OpenAPI spec")
}

fun testRetrofitGenerator() {
    val retrofitGenerator = RetrofitGenerator()
    
    // Sample API operations
    val operations = listOf(
        ApiOperation(
            functionName = "createNoShowAlert",
            httpMethod = "POST",
            path = "/v1/circles/{circleid}/scheduled/alerts",
            pathParameters = listOf(PathParameter("circleId", "circleid")),
            requestBody = RequestBody("NoShowAlertRequest"),
            responseType = "NoShowAlertResponse",
            documentation = "Creates a new no-show alert"
        ),
        ApiOperation(
            functionName = "getNoShowAlerts",
            httpMethod = "GET", 
            path = "/v1/circles/{circleid}/users/{userid}/scheduled/alerts",
            pathParameters = listOf(
                PathParameter("circleId", "circleid"),
                PathParameter("userId", "userid")
            ),
            requestBody = null,
            responseType = "NoShowAlertsResponse",
            documentation = "Gets all no-show alerts for a user"
        ),
        ApiOperation(
            functionName = "deleteNoShowAlert",
            httpMethod = "DELETE",
            path = "/v1/circles/{circleid}/users/{userid}/scheduled/alerts/{alertid}",
            pathParameters = listOf(
                PathParameter("circleId", "circleid"),
                PathParameter("userId", "userid"),
                PathParameter("alertId", "alertid")
            ),
            requestBody = null,
            responseType = null,
            documentation = "Deletes a no-show alert"
        )
    )
    
    // Generate API interface
    val apiFile = retrofitGenerator.generateRetrofitApi(
        "NoShowAlert",
        "com.life360.android.noshowalert.data.remote.retrofit",
        operations
    )
    
    // Sample data models
    val models = listOf(
        DataModel(
            name = "NoShowAlertRequest",
            properties = listOf(
                ModelProperty("recipientUserId", "string", true),
                ModelProperty("recipientTimeZone", "string", true),
                ModelProperty("alert", "NoShowAlertData", true)
            )
        ),
        DataModel(
            name = "NoShowAlertData",
            properties = listOf(
                ModelProperty("type", "string", true),
                ModelProperty("triggerCondition", "string", true),
                ModelProperty("criticalAlert", "boolean", true),
                ModelProperty("runAt", "zoneddatetime", true),
                ModelProperty("placeId", "string", true),
                ModelProperty("userId", "string", true),
                ModelProperty("repeatRecipientTime", "NoShowAlertRepeatData", false)
            )
        ),
        DataModel(
            name = "NoShowAlertResponse",
            properties = listOf(
                ModelProperty("data", "NoShowAlertResponseData", true)
            )
        )
    )
    
    // Generate data classes
    val dataClassFiles = retrofitGenerator.generateDataClasses(
        models, 
        "com.life360.android.noshowalert.data.remote.retrofit"
    )
    
    // Write files
    val outputDir = File("output/retrofit")
    outputDir.mkdirs()
    
    File(outputDir, "${apiFile.name}.kt").writeText(apiFile.toString())
    dataClassFiles.forEach { file ->
        File(outputDir, "${file.name}.kt").writeText(file.toString())
    }
    
    println("Generated ${dataClassFiles.size + 1} Retrofit files")
}

fun testSwiftGenerator() {
    val swiftGenerator = SwiftGeneratorSimple()
    
    // Sample Swift operations - including all operations from the sample API
    val operations = listOf(
        SwiftApiOperation(
            functionName = "createNoShowAlert",
            className = "CreateNoShowAlertRequest",
            httpMethod = "POST",
            path = "/v1/circles/{circleid}/scheduled/alerts",
            mockPath = "/v1/circles/198ef0d9-744b-447b-b90f-c6a760032911/scheduled/alerts",
            parameters = emptyList(),
            queryParameter = "NoShowAlertsQuery",
            requestBodyType = "CreateNoShowAlertRequestBody",
            returnType = "NoShowAlert",
            responseType = "NoShowAlertsResponse",
            documentation = "Creates a NoShowAlert in cloud and returns the status object.\\n- Parameter query: Must be NoShowAlert.createNoShowAlert, contains data for the new alert to be created.\\n- Returns: The newly created alert as a NoShowAlert instance.\\n- Throws: An error if the operation fails."
        ),
        SwiftApiOperation(
            functionName = "updateNoShowAlert",
            className = "UpdateNoShowAlertRequest",
            httpMethod = "PATCH",
            path = "/v1/circles/{circleid}/users/{userid}/scheduled/alerts/{alertid}",
            mockPath = "/v1/circles/198ef0d9-744b-447b-b90f-c6a760032911/users/123/scheduled/alerts/456",
            parameters = emptyList(),
            queryParameter = "NoShowAlertsQuery",
            requestBodyType = "UpdateNoShowAlertRequestBody",
            returnType = "NoShowAlert",
            responseType = "NoShowAlertsResponse",
            documentation = "Updates a NoShowAlert in cloud and returns the updated alert.\\n- Parameter query: Must be NoShowAlertsQuery.updateNoShowAlert, contains the alert to be updated.\\n- Returns: The updated alert as a NoShowAlert instance.\\n- Throws: An error if the operation fails."
        ),
        SwiftApiOperation(
            functionName = "deleteNoShowAlert",
            className = "DeleteNoShowAlertRequest",
            httpMethod = "DELETE",
            path = "/v1/circles/{circleid}/users/{userid}/scheduled/alerts/{alertid}",
            mockPath = "/v1/circles/198ef0d9-744b-447b-b90f-c6a760032911/users/123/scheduled/alerts/456",
            parameters = emptyList(),
            queryParameter = "NoShowAlertsQuery",
            requestBodyType = null,
            returnType = null,
            responseType = null,
            documentation = "Delete a NoShowAlert in cloud\\n- Parameter query: Must be NoShowAlertsQuery.deleteNoShowAlert, contains the alert to be canceled.\\n- Throws: An error if the operation fails."
        ),
        SwiftApiOperation(
            functionName = "getAllNoShowAlerts",
            className = "GetAllNoShowAlertsRequest",
            httpMethod = "GET",
            path = "/v1/circles/{circleid}/users/{userid}/scheduled/alerts",
            mockPath = "/v1/circles/198ef0d9-744b-447b-b90f-c6a760032911/users/123/scheduled/alerts",
            parameters = emptyList(),
            queryParameter = "NoShowAlertsQuery",
            requestBodyType = null,
            returnType = "[NoShowAlert]",
            responseType = "NoShowAlertsListResponse",
            documentation = "Gets the list of all NoShowAlerts for the current user.\\n\\n- Parameter query: NoShowAlertsQuery for getting all the no show alerts for a user\\n- Returns: A list of no show alerts or a NoShowAlerts error\\n- Throws: An error if the operation fails."
        ),
        SwiftApiOperation(
            functionName = "getNoShowAlert",
            className = "GetNoShowAlertRequest",
            httpMethod = "GET",
            path = "/v1/circles/{circleid}/users/{userid}/scheduled/alerts/{alertid}",
            mockPath = "/v1/circles/198ef0d9-744b-447b-b90f-c6a760032911/users/123/scheduled/alerts/456",
            parameters = listOf(
                SwiftParameter("recipientId", "String"),
                SwiftParameter("userId", "String"),
                SwiftParameter("circleId", "String")
            ),
            queryParameter = null,
            requestBodyType = null,
            returnType = "NoShowAlert",
            responseType = "NoShowAlertsResponse",
            documentation = "Gets the no show alert that corresponds to the provided parameters\\n- Parameters:\\n  - recipientId: Recipient user id to get the alert for\\n  - userId: User id that the alert targets\\n  - circleId: Circle id that the alert belongs in\\n- Returns: A NoShowAlert on success\\n- Throws: An error if the operation fails."
        )
    )
    
    // Sample Swift models
    val models = listOf(
        SwiftDataModel(
            name = "NoShowAlertsResponse",
            properties = listOf(
                SwiftProperty("recipientUserId", "String"),
                SwiftProperty("recipientTimeZone", "String"),
                SwiftProperty("id", "String"),
                SwiftProperty("alert", "AlertData")
            ),
            documentation = "Type used for decoding payloads received from the API about NoShowAlerts"
        ),
        SwiftDataModel(
            name = "AlertData",
            properties = listOf(
                SwiftProperty("type", "String"),
                SwiftProperty("triggerCondition", "String"),
                SwiftProperty("criticalAlert", "Bool"),
                SwiftProperty("runAt", "Date"),
                SwiftProperty("placeId", "String"),
                SwiftProperty("userId", "String")
            ),
            documentation = "Alert data structure"
        )
    )
    
    // Generate all Swift files  
    val outputDir = File("output/swift")
    swiftGenerator.generateAllSwiftFiles(
        "NoShowAlerts",
        "NoShowAlerts", 
        operations,
        models,
        outputDir
    )
    
    println("Generated Swift API files in output/swift directory")
}
