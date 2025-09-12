import Foundation
import Alamofire

/// A simple Pet Store API for testing the generator
@available(iOS 13.0, macOS 10.15, tvOS 13.0, watchOS 6.0, *)
public class PetStoreAPIAPI {
    
    private let baseURL: String
    private let session: Session
    
    /// Initialize the API client
    /// - Parameters:
    ///   - baseURL: The base URL for the API
    ///   - session: The Alamofire session to use (optional)
    public init(baseURL: String, session: Session = .default) {
        self.baseURL = baseURL
        self.session = session
    }
    
    // MARK: - Generated API Methods
    
    {{GENERATED_METHODS}}
}

// MARK: - Error Handling

/// API error types
public enum PetStoreAPIError: Error {
    case invalidURL
    case noData
    case decodingError(Error)
    case networkError(Error)
    case serverError(Int, String)
}

extension PetStoreAPIError: LocalizedError {
    public var errorDescription: String? {
        switch self {
        case .invalidURL:
            return "Invalid URL"
        case .noData:
            return "No data received"
        case .decodingError(let error):
            return "Decoding error: \(error.localizedDescription)"
        case .networkError(let error):
            return "Network error: \(error.localizedDescription)"
        case .serverError(let code, let message):
            return "Server error \(code): \(message)"
        }
    }
}