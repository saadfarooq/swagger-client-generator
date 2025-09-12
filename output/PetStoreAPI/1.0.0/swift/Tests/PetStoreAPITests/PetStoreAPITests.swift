import XCTest
@testable import PetStoreAPI

final class PetStoreAPITests: XCTestCase {
    
    var api: PetStoreAPIAPI!
    
    override func setUp() {
        super.setUp()
        api = PetStoreAPIAPI(baseURL: "https://api.example.com")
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