//
//  DeleteNoShowAlertRequest.swift
//  Life360
//
//  Created by Angie Thai on 7/21/25.
//  Copyright © 2025 Life360. All rights reserved.
//

import Dependencies
import Foundation
import L360NetworkKit

class DeleteNoShowAlertRequest: NoShowAlertsRequestWithNoResult, HTTPDELETERequest {
    typealias RequestBody = Empty
    typealias ResponseObject = NoShowAlertsEmptyResponseObject

    let httpBody: RequestBody = Empty()
    let responseContentType: HTTPContentType = .none

    let responseParser: (Data) throws -> ResponseObject = {
        data in
        if data.isEmpty { return ResponseObject() }
        return try JSONDecoder().decode(ResponseObject.self, from: data)
    }

    init(
        circleId: String,
        userId: String,
        alertId: String,
        host: String
    ) {
        super.init(
            circleId: circleId,
            host: host
        )

        if nsaDevSettings.useMockApis {
            self.path = "/Life360/scheduled-alerts/1.1.0/v1/circles/198ef0d9-744b-447b-b90f-c6a760032911/users/198ef0d9-744b-447b-b90f-c6a760032911/scheduled/alerts/198ef0d9-744b-447b-b90f-c6a760032911"
        } else {
            self.path = "/v1/circles/\(circleId)/users/\(userId)/scheduled/alerts/\(alertId)"
        }
    }

    @Dependency(\.nsaDevSettings) private var nsaDevSettings
}
