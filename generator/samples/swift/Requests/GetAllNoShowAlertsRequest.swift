//
//  GetAllNoShowAlertsRequest.swift
//  Life360
//
//  Created by Angie Thai on 7/22/25.
//  Copyright © 2025 Life360. All rights reserved.
//

import Dependencies
import Foundation
import L360NetworkKit

class GetAllNoShowAlertsRequest: NoShowAlertsRequests, HTTPGETRequest {
    typealias RequestBody = Empty
    typealias ResponseObject = NoShowAlertsListResponseObject

    let httpBody = RequestBody()

    let responseParser = NoShowAlertsRequests.responseParser(withResponseObjectType: ResponseObject.self)

    let requestContentType = HTTPContentType.none
    let responseContentType = HTTPContentType.json

    init(
        circleId: String,
        userId: String,
        host: String
    ) {
        super.init(
            circleId: circleId,
            host: host
        )
        if nsaDevSettings.useMockApis {
            self.path = "/Life360/scheduled-alerts/1.1.0/v1/circles/198ef0d9-744b-447b-b90f-c6a760032911/users/198ef0d9-744b-447b-b90f-c6a760032911/scheduled/alerts"
        } else {
            self.path = "/v1/circles/\(circleId)/users/\(userId)/scheduled/alerts"
        }
    }

    public var deduplicationKey: DeduplicationKey { return .urlRequestWithoutCommonUniqueHeaders }

    @Dependency(\.nsaDevSettings) private var nsaDevSettings
}
