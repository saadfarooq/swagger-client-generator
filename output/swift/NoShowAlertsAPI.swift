import Foundation
import MacroKit

public protocol NoShowAlertsAPI {

  func createNoShowAlert(query: NoShowAlertsQuery) -> NoShowAlert
  func updateNoShowAlert(query: NoShowAlertsQuery) -> NoShowAlert
  func deleteNoShowAlert(query: NoShowAlertsQuery)
  func getAllNoShowAlerts(query: NoShowAlertsQuery) -> [NoShowAlert]
  func getNoShowAlert(
    recipientId: String,
    userId: String,
    circleId: String
  ) -> NoShowAlert

}
