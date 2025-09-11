//
//  UpdateNoShowAlertRequest.swift
//  Life360
//
//  Created by Angie Thai on 7/20/25.
//  Copyright © 2025 Life360. All rights reserved.
//

import Dependencies
import Foundation
import L360NetworkKit

class UpdateNoShowAlertRequest: NoShowAlertsRequests, HTTPPATCHRequest {
    typealias ResponseObject = NoShowAlertsResponseObject<NoShowAlertsResponse>

    var httpBody: UpdateNoShowAlertRequestBody {
        return updateNoShowAlertRequestBody
    }

    let requestParser = NoShowAlertsRequests.requestParser(withRequestObjectType: UpdateNoShowAlertRequestBody.self)
    let responseParser = NoShowAlertsRequests.responseParser(withResponseObjectType: ResponseObject.self)

    init(
        circleId: String,
        updateNoShowAlertRequestBody: UpdateNoShowAlertRequestBody,
        host: String
    ) {
        self.updateNoShowAlertRequestBody = updateNoShowAlertRequestBody
        let userId = updateNoShowAlertRequestBody.alert.creatorId
        let alertId = updateNoShowAlertRequestBody.alert.id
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

    let updateNoShowAlertRequestBody: UpdateNoShowAlertRequestBody

    @Dependency(\.nsaDevSettings) private var nsaDevSettings
}
