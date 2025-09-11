//
//  NoShowAlertsAPI.swift
//  NoShowAlerts
//
//  Created by Angie Thai on 7/14/25.
//

import Foundation
import MacroKit

@AutoMock
public protocol NoShowAlertsAPI {
    /// Creates a NoShowAlert in cloud and returns the status object.
    /// - Parameter query: Must be NoShowAlert.createNoShowAlert, contains data for the new alert to be created.
    /// - Returns: The newly created alert as a NoShowAlert instance.
    /// - Throws: An error if the operation fails.
    func createNoShowAlert(query: NoShowAlertsQuery) async throws(NoShowAlertsError) -> NoShowAlert

    /// Updates a NoShowAlert in cloud and returns the updated alert.
    /// - Parameter query: Must be NoShowAlertsQuery.updateNoShowAlert, contains the alert to be updated.
    /// - Returns: The updated alert as a NoShowAlert instance.
    /// - Throws: An error if the operation fails.
    func updateNoShowAlert(query: NoShowAlertsQuery) async throws(NoShowAlertsError) -> NoShowAlert

    /// Delete a NoShowAlert in cloud
    /// - Parameter query: Must be NoShowAlertsQuery.deleteNoShowAlert, contains the alert to be canceled.
    /// - Throws: An error if the operation fails.
    func deleteNoShowAlert(query: NoShowAlertsQuery) async throws(NoShowAlertsError)

    /// Gets the list of all NoShowAlerts for the current user.
    ///
    /// - Parameter query: NoShowAlertsQuery for getting all the no show alerts for a user
    /// - Returns: A list of no show alerts or a NoShowAlerts error
    /// - Throws: An error if the operation fails.
    func getAllNoShowAlerts(query: NoShowAlertsQuery) async throws(NoShowAlertsError) -> [NoShowAlert]

    /// Gets the no show alert that corresponds to the provided parameters
    /// - Parameters:
    ///   - recipientId: Recipient user id to get the alert for
    ///   - userId: User id that the alert targets
    ///   - circleId: Circle id that the alert belongs in
    /// - Returns: A NoShowAlert on success
    /// - Throws: An error if the operation fails.
    func getNoShowAlert(withRecipient recipientId: String, forUser userId: String, inCircle circleId: String) async throws(NoShowAlertsError) -> NoShowAlert
}
