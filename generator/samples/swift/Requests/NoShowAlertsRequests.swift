//
//  NoShowAlertsRequests.swift
//  NoShowAlerts
//
//  Created by Angie Thai on 7/16/25.
//

import Dependencies
import Foundation
import L360NetworkKit

class NoShowAlertsRequests {
    static func requestParser<RequestObject: Encodable>(
        withRequestObjectType: RequestObject.Type
    ) -> ((RequestObject) throws -> Data) {
        return { data in
            let encoder = JSONEncoder()
            encoder.dateEncodingStrategy = .iso8601
            return try encoder.encode(data)
        }
    }

    static func responseParser<ResponseObject: Decodable>(
        withResponseObjectType: ResponseObject.Type
    ) -> ((Data) throws -> ResponseObject) {
        return { data in
            let decoder = JSONDecoder()
            decoder.dateDecodingStrategy = .iso8601
            return try decoder.decode(ResponseObject.self, from: data)
        }
    }

    var headers: HTTPHeaders
    let id = UUID()
    let host: String
    var path: String

    init(
        circleId: String,
        host: String
    ) {
        self.host = host
        self.headers = [
            "circleId": circleId
        ]
        self.path = ""

        if nsaDevSettings.useMockApis {
            self.headers["Authorization"] = "Bearer Thes3tocto!archewetcoda"
            self.headers["Content-Type"] = "application/json"
            self.headers["User-Agent"] = "SafetyMapKoko/22.9.0/DAD0E322-5808-403E-AE54-9B2D4478CFF7"
        }
    }

    func url(forBaseURL baseURL: URL?) throws -> URL {
        guard let baseURL else { throw NetworkError.urlError(URLError(.badURL)) }
        return try baseURL.updateHost(to: host, with: path)
    }

    @Dependency(\.nsaDevSettings) private var nsaDevSettings
}

class NoShowAlertsRequestWithNoResult: NoShowAlertsRequests {
    struct ResponseObject: Decodable {
        let empty: Empty

        init(from decoder: Decoder) throws {
            let container = try decoder.container(keyedBy: CodingKeys.self)
            if container.contains(.error) {
                throw NoShowAlertsError.parsingError()
            } else {
                empty = try Empty(from: decoder)
            }
        }

        init() { empty = Empty() }

        enum CodingKeys: String, CodingKey {
            case error
        }
    }
}
