import XCTest
@testable import {{API_NAME}}

final class {{API_NAME}}Tests: XCTestCase {
    
    var api: {{API_NAME}}API!
    
    override func setUp() {
        super.setUp()
        api = {{API_NAME}}API(baseURL: "https://api.example.com")
    }
    
    override func tearDown() {
        api = nil
        super.tearDown()
    }
    
    func testAPIInitialization() {
        XCTAssertNotNil(api)
    }
    
    // MARK: - Generated Tests
    
    {{GENERATED_TESTS}}
}