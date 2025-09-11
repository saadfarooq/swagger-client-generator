//
//  NoShowAlertsError.swift
//  NoShowAlerts
//
//  Created by Angie Thai on 7/15/25.
//

import Foundation
import NetworkKit

public enum NoShowAlertsError: LocalizedError {
    case alertNotFound
    case placeDoesNotExist
    case alertExpired
    case unknown
    case notImplemented
    case invalidQuery
    case coreDataError(underlyingError: Error)
    case networkError(underlyingError: NetworkError)
    case otherUnderlyingError(_ underlyingError: Error)
    case parsingError(message: String? = nil)

    public var errorDescription: String? {
        switch self {
        case .alertNotFound:
            return "A no show alert was not found for the given query."
        case .placeDoesNotExist:
            return "The place associated with the alert no longer exists."
        case .alertExpired:
            return "The no show alert has expired."
        case .unknown:
            return "An unknown error occurred."
        case .notImplemented:
            return "This is not yet implemented."
        case .invalidQuery:
            return "Invalid query."
        case .coreDataError(let underlyingError):
            return "Received a CoreData error: \(underlyingError)"
        case .networkError(let underlyingError):
            return "Received a network error: \(underlyingError)"
        case .otherUnderlyingError(let underlyingError):
            return "Received underlying error: \(underlyingError)"
        case .parsingError(let message):
            return "Parsing error: \(message ?? "")"
        }
    }
}
