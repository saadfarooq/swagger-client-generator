//
//  NoShowAlertsResponse.swift
//  NoShowAlerts
//
//  Created by Angie Thai on 7/16/25.
//

import Dependencies
import Foundation
import L360NetworkKit

/// Type used for decoding payloads received from the API about NoShowAlerts
public struct NoShowAlertsResponse: Decodable {
    public let recipientUserId: String
    public let recipientTimeZone: String
    public let id: String

    public let alert: AlertData
}

/// Standard parsing for responses to NSA requests:
/// expects the response to be either `data` or `error`,
/// if `data` then it will be parsed into an instance of Result.
/// A Request type can opt in to using it by doing
///     `typealias ResponseObject = NoShowAlertsResponseObject<MyResponse>`
struct NoShowAlertsResponseObject<Result: Decodable>: Decodable {
    let result: Result

    init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if container.contains(.error) {
            throw NoShowAlertsError.parsingError()
        } else {
            result = try container.decode(Result.self, forKey: .data)
        }
    }

    enum CodingKeys: String, CodingKey {
        case error
        case data
    }
}

struct NoShowAlertsListResponseObject: Decodable {
    let alerts: [NoShowAlertsResponse]

    init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)

        let dataContainer = try container.nestedContainer(keyedBy: NestedKeys.self, forKey: .data)
        self.alerts = try dataContainer.decode([NoShowAlertsResponse].self, forKey: .items)
    }

    enum NestedKeys: String, CodingKey {
        case items
    }

    enum CodingKeys: String, CodingKey {
        case data
        case error
    }
}

struct NoShowAlertsEmptyResponseObject: Decodable {
    let result: Empty

    init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if container.contains(.error) {
            throw NoShowAlertsError.parsingError()
        } else {
            result = try Empty(from: decoder)
        }
    }

    init() { result = Empty() }

    enum CodingKeys: String, CodingKey {
        case error
    }
}
