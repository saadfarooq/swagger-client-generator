import Foundation

// MARK: - Generated Models

{{GENERATED_MODELS}}

// MARK: - Common Extensions

extension Encodable {
    func asDictionary() throws -> [String: Any] {
        let data = try JSONEncoder().encode(self)
        guard let dictionary = try JSONSerialization.jsonObject(with: data, options: .allowFragments) as? [String: Any] else {
            throw {{API_NAME}}Error.decodingError(NSError(domain: "EncodingError", code: 0, userInfo: [NSLocalizedDescriptionKey: "Failed to convert to dictionary"]))
        }
        return dictionary
    }
}