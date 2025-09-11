//
//  CreateNoShowAlertRequest.swift
//  Life360
//
//  Created by Angie Thai on 7/18/25.
//  Copyright © 2025 Life360. All rights reserved.
//

import Dependencies
import Foundation
import L360NetworkKit

class CreateNoShowAlertRequest: NoShowAlertsRequests, HTTPPOSTRequest {
    typealias ResponseObject = NoShowAlertsResponseObject<NoShowAlertsResponse>

    var httpBody: CreateNoShowAlertRequestBody {
        return createNoShowAlertRequestBody
    }

    let requestParser = NoShowAlertsRequests.requestParser(withRequestObjectType: CreateNoShowAlertRequestBody.self)
    let responseParser = NoShowAlertsRequests.responseParser(withResponseObjectType: ResponseObject.self)

    init(
        circleId: String,
        createNoShowAlertRequestBody: CreateNoShowAlertRequestBody,
        host: String
    ) {
        self.createNoShowAlertRequestBody = createNoShowAlertRequestBody
        super.init(
            circleId: circleId,
            host: host
        )

        if nsaDevSettings.useMockApis {
            self.path = "/Life360/scheduled-alerts/1.1.0/v1/circles/198ef0d9-744b-447b-b90f-c6a760032911/scheduled/alerts"
        } else {
            self.path = "/v1/circles/\(circleId)/scheduled/alerts"
        }
    }

    let createNoShowAlertRequestBody: CreateNoShowAlertRequestBody

    @Dependency(\.nsaDevSettings) private var nsaDevSettings
}
