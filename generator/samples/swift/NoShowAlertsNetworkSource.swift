//
//  NoShowAlertsNetworkSource.swift
//  Life360
//
//  Created by Angie Thai on 7/24/25.
//  Copyright © 2025 Life360. All rights reserved.
//

import DataKit
import L360NetworkKit

public final class NoShowAlertsNetworkSource: NetworkDataSource<NoShowAlert, NoShowAlertsQuery, NoShowAlertsNetworkProvider> {

    func getAllNoShowAlerts(query: NoShowAlertsQuery) async throws(NoShowAlertsError) -> [NoShowAlert] {
        try await provider.getAllNoShowAlerts(query: query)
    }

    func createNoShowAlert(query: NoShowAlertsQuery) async throws(NoShowAlertsError) -> NoShowAlert {
        try await provider.createNoShowAlert(query: query)
    }

    func updateNoShowAlert(query: NoShowAlertsQuery) async throws(NoShowAlertsError) -> NoShowAlert {
        try await provider.updateNoShowAlert(query: query)
    }

    func deleteNoShowAlert(query: NoShowAlertsQuery) async throws(NoShowAlertsError) {
        try await provider.deleteNoShowAlert(query: query)
    }
}
