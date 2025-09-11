//
//  NoShowAlertsQuery.swift
//  NoShowAlerts
//
//  Created by Angie Thai on 7/15/25.
//

import DataKit
import Foundation

public struct CreateNoShowAlertRequestBody: Encodable {
    let recipientUserId: String
    let recipientTimeZone: String

    let alert: AlertData

    public init(
        recipientUserId: String,
        recipientTimeZone: String,
        alert: AlertData
    ) {
        self.recipientUserId = recipientUserId
        self.recipientTimeZone = recipientTimeZone
        self.alert = alert
    }
}

public struct UpdateNoShowAlertRequestBody: Encodable {
    let alert: NoShowAlert

    public init(alert: NoShowAlert) {
        self.alert = alert
    }

    public func encode(to encoder: Encoder) throws {
        var container = encoder.container(keyedBy: CodingKeys.self)
        try container.encode(alert.creatorId, forKey: .recipientUserId)
        try container.encode(alert.creatorTimeZone, forKey: .recipientTimeZone)
        try container.encode(alert.alertData, forKey: .alert)
    }

    private enum CodingKeys: String, CodingKey {
        case recipientUserId
        case recipientTimeZone
        case alert
    }
}

public enum NoShowAlertsQuery: DataQuery {
    case getAllNoShowAlerts(circleId: String, recipientId: String, ttl: DataKit.TTL = .fiveMinutes)
    case createNoShowAlert(circleId: String, placeName: String, body: CreateNoShowAlertRequestBody)
    case updateNoShowAlert(circleId: String, placeName: String, body: UpdateNoShowAlertRequestBody)
    case deleteNoShowAlert(circleId: String, creatorId: String, alertId: String)

    public var ttl: DataKit.TTL {
        switch self {
        case .getAllNoShowAlerts(_, _, let ttl):
            return ttl
        case .createNoShowAlert, .updateNoShowAlert, .deleteNoShowAlert:
            return .none
        }
    }
}
