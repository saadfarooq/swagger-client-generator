//
//  NoShowAlertsNetworkProvider.swift
//  NoShowAlerts
//
//  Created by Angie Thai on 7/15/25.
//

import Combine
import CrossProcess
import DataKit
import Dependencies
import L360NetworkKit
import NetworkKit

public class NoShowAlertsNetworkProvider: DataProvider {
    public typealias Object = NoShowAlert
    public typealias Query = NoShowAlertsQuery

    public let errorPublisher = PassthroughSubject<Error, Never>()

    public var objectStream: AnyPublisher<[NoShowAlert], Never> {
        objectPublisher.eraseToAnyPublisher()
    }

    public func getLatestStreamValue() -> [NoShowAlert] {
        return objectPublisher.value
    }

    public func getObjects(query: NoShowAlertsQuery?) async throws(NoShowAlertsError) -> [NoShowAlert] {
        return []
    }

    public init(
        provider: NetworkProviding = L360NetworkProvider.shared
    ) {
        self.provider = provider
    }

    public func getAllNoShowAlerts(query: NoShowAlertsQuery) async throws(NoShowAlertsError) -> [NoShowAlert] {
        guard case .getAllNoShowAlerts(let circleId, let recipientId, _) = query else {
            throw .invalidQuery
        }

        do {
            let request = GetAllNoShowAlertsRequest(
                circleId: circleId,
                userId: recipientId,
                host: nsaDevSettings.useMockApis ? NoShowAlertsHosts.swaggerMock : SystemInfo.platformEnvironment.noShowAlertsHost
            )
            let response = try await provider.execute(request)
            let noShowAlertsResponse: [NoShowAlertsResponse] = response.object.alerts
            let places: [Place] = placeManager.allPlacesCurrentValue
            let noShowAlerts: [NoShowAlert] = try noShowAlertsResponse.compactMap { response in
                if nsaDevSettings.useMockApis {
                    return try NoShowAlert(nsaResponse: response, placeName: "MockPlace", circleId: circleId)
                } else {
                    let existingPlace = places.first(where: { $0.id == response.alert.placeId })
                    return try NoShowAlert(nsaResponse: response, placeName: existingPlace?.name ?? existingPlace?.address ?? "", circleId: circleId)
                }
            }
            return noShowAlerts
        } catch let error as NoShowAlertsError {
            throw error
        } catch let error as NetworkError {
            throw .networkError(underlyingError: error)
        } catch {
            throw .otherUnderlyingError(error)
        }
    }

    public func createNoShowAlert(query: NoShowAlertsQuery) async throws(NoShowAlertsError) -> NoShowAlert {
        guard case .createNoShowAlert(let circleId, let placeName, let createNoShowAlertRequestBody) = query else {
            throw .invalidQuery
        }

        do {
            let request = CreateNoShowAlertRequest(
                circleId: circleId,
                createNoShowAlertRequestBody: createNoShowAlertRequestBody,
                host: nsaDevSettings.useMockApis ? NoShowAlertsHosts.swaggerMock : SystemInfo.platformEnvironment.noShowAlertsHost
            )
            let response = try await provider.execute(request)
            let noShowAlertResponse = response.object.result
            let noShowAlert = try NoShowAlert(nsaResponse: noShowAlertResponse, placeName: placeName, circleId: circleId)
            return noShowAlert
        } catch let error as NoShowAlertsError {
            throw error
        } catch let error as NetworkError {
            throw .networkError(underlyingError: error)
        } catch {
            throw .otherUnderlyingError(error)
        }
    }

    public func updateNoShowAlert(query: NoShowAlertsQuery) async throws(NoShowAlertsError) -> NoShowAlert {
        guard case .updateNoShowAlert(let circleId, let placeName, let updateNoShowAlertRequestBody) = query else {
            throw .invalidQuery
        }

        do {
            let request = UpdateNoShowAlertRequest(
                circleId: circleId,
                updateNoShowAlertRequestBody: updateNoShowAlertRequestBody,
                host: nsaDevSettings.useMockApis ? NoShowAlertsHosts.swaggerMock : SystemInfo.platformEnvironment.noShowAlertsHost
            )
            let response = try await provider.execute(request)
            let noShowAlertResponse = response.object.result
            let noShowAlert = try NoShowAlert(nsaResponse: noShowAlertResponse, placeName: placeName, circleId: circleId)
            return noShowAlert
        } catch let error as NoShowAlertsError {
            throw error
        } catch let error as NetworkError {
            throw .networkError(underlyingError: error)
        } catch {
            throw .otherUnderlyingError(error)
        }
    }

    public func deleteNoShowAlert(query: NoShowAlertsQuery) async throws(NoShowAlertsError) {
        guard case .deleteNoShowAlert(let circleId, let userId, let alertId) = query else {
            throw .invalidQuery
        }

        do {
            let request = DeleteNoShowAlertRequest(
                circleId: circleId,
                userId: userId,
                alertId: alertId,
                host: nsaDevSettings.useMockApis ? NoShowAlertsHosts.swaggerMock : SystemInfo.platformEnvironment.noShowAlertsHost
            )
            // returns 204 no content
            try await provider.execute(request)
        } catch let error as NoShowAlertsError {
            throw error
        } catch let error as NetworkError {
            throw .networkError(underlyingError: error)
        } catch {
            throw .otherUnderlyingError(error)
        }
    }

    // MARK: - Private

    private let objectPublisher = CurrentValueSubject<[NoShowAlert], Never>([])

    private let provider: NetworkProviding
    @Dependency(\.nsaDevSettings) private var nsaDevSettings
    @Inject(\.placeManager) private var placeManager
}

public enum NoShowAlertsHosts {
    static let swaggerMock = "virtserver.swaggerhub.com"
}
