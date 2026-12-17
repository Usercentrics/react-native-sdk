
import Foundation
import Usercentrics
import UsercentricsUI
import UIKit
import react_native_usercentrics


enum FakeUsercentricsError: Error {
  case test
}

final class FakeUsercentricsManager: UsercentricsManager {

  var alreadyConfigured: Bool = false

  var restoreControllerId: String?

  var getTCStringValue: String?
  var getControllerIdValue: String?
  var getABTestingVariantValue: String?

  var configureOptions: UsercentricsOptions?
  var isReadySuccessCompletion: UsercentricsReadyStatus?
  var isReadyErrorCompletion: Error?

  var restoreUserSessionSuccess: UsercentricsReadyStatus?
  var restoreUserSessionError: Error?

  var clearUserSessionSuccess: UsercentricsReadyStatus?
  var clearUserSessionError: Error?

  func isReady(onSuccess: @escaping ((UsercentricsReadyStatus) -> Void), onFailure: @escaping ((Error) -> Void)) {
    if let isReadySuccessCompletion = isReadySuccessCompletion {
      onSuccess(isReadySuccessCompletion)
    }

    if let isReadyErrorCompletion = isReadyErrorCompletion {
      onFailure(isReadyErrorCompletion)
    }
  }

  func configure(options: UsercentricsOptions) {
    self.configureOptions = options
    alreadyConfigured = true
  }

  func restoreUserSession(controllerId: String, onSuccess: @escaping ((UsercentricsReadyStatus) -> Void), onFailure: @escaping ((Error) -> Void)) {
    self.restoreControllerId = controllerId
    
    if let restoreUserSessionSuccess = restoreUserSessionSuccess {
      onSuccess(restoreUserSessionSuccess)
    }

    if let restoreUserSessionError = restoreUserSessionError {
      onFailure(restoreUserSessionError)
    }
  }

  func getTCString(callback: @escaping (String) -> Void) {
    callback(getTCStringValue!)
  }

  func getControllerId() -> String {
    return getControllerIdValue!
  }

  func getABTestingVariant() -> String? {
    return getABTestingVariantValue!
  }

  var getConsentsResponse: [UsercentricsServiceConsent]?
  func getConsents() -> [UsercentricsServiceConsent] {
    return getConsentsResponse!
  }

  var getCMPDataResponse: UsercentricsCMPData?
  func getCMPData() -> UsercentricsCMPData {
    return getCMPDataResponse!
  }

  var getUserSessionDataResponse: String?
  func getUserSessionData() -> String {
    return getUserSessionDataResponse!
  }

  var getUSPDataResponse: CCPAData?
  func getUSPData() -> CCPAData {
    return getUSPDataResponse!
  }

  var getGPPDataResponse: GppData?
  func getGPPData() -> GppData {
    return getGPPDataResponse!
  }

  var getGPPStringResponse: String?
  func getGPPString() -> String? {
    return getGPPStringResponse
  }

  var setGPPConsentSectionName: String?
  var setGPPConsentFieldName: String?
  var setGPPConsentValue: Any?
  func setGPPConsent(sectionName: String, fieldName: String, value: Any) {
    self.setGPPConsentSectionName = sectionName
    self.setGPPConsentFieldName = fieldName
    self.setGPPConsentValue = value
  }

  var gppSectionChangeCallback: ((GppSectionChangePayload) -> Void)?
  func onGppSectionChange(callback: @escaping (GppSectionChangePayload) -> Void) -> UsercentricsDisposableEvent<GppSectionChangePayload> {
    gppSectionChangeCallback = callback
    return UsercentricsDisposableEvent(callback: { payload in
      if let payload = payload { callback(payload) }
    })
  }

  var consentUpdatedCallback: ((UpdatedConsentPayload) -> Void)?
  var onConsentUpdatedCalls = 0
  func onConsentUpdated(callback: @escaping (UpdatedConsentPayload) -> Void) -> UsercentricsDisposableEvent<UpdatedConsentPayload> {
    consentUpdatedCallback = callback
    onConsentUpdatedCalls += 1
    return UsercentricsDisposableEvent(callback: { payload in
      if let payload = payload { callback(payload) }
    })
  }

  var getTCFDataResponse: TCFData?
  func getTCFData(callback: @escaping (TCFData) -> Void) {
    callback(getTCFDataResponse!)
  }

  var getDpsMetadataResponse: [String: Any]?
  var getDpsMetadataTemplateId: String?
  func getDpsMetadata(templateId: String) -> [String: Any]? {
    getDpsMetadataTemplateId = templateId
    return getDpsMetadataResponse
  }

  var getAdditionalConsentModeDataResponse: AdditionalConsentModeData?
  func getAdditionalConsentModeData() -> AdditionalConsentModeData {
    return getAdditionalConsentModeDataResponse!
  }

  func setTCFUIAsClosed() {
  }

  func setTCFUIAsOpen() {
  }

  var changeLanguageValue: String? = nil
  var changeLanguageError: Error? = nil
  func changeLanguage(language: String, onSuccess: @escaping (() -> Void), onFailure: @escaping ((Error) -> Void)) {
    changeLanguageValue = language
    if let changeLanguageError = changeLanguageError {
      onFailure(changeLanguageError)
    } else {
      onSuccess()
    }
  }

  var acceptAllForTCFConsentType: UsercentricsConsentType?
  var acceptAllForTCFFromLayer: TCFDecisionUILayer?
  var acceptAllForTCFResponse: [UsercentricsServiceConsent]?
  func acceptAllForTCF(fromLayer: TCFDecisionUILayer, consentType: UsercentricsConsentType) -> [UsercentricsServiceConsent] {
    acceptAllForTCFFromLayer = fromLayer
    acceptAllForTCFConsentType = consentType
    return acceptAllForTCFResponse!
  }

  var acceptAllConsentType: UsercentricsConsentType?
  var acceptAllResponse: [UsercentricsServiceConsent]?
  func acceptAll(consentType: UsercentricsConsentType) -> [UsercentricsServiceConsent] {
    acceptAllConsentType = consentType
    return acceptAllResponse!
  }

  var denyAllForTCFConsentType: UsercentricsConsentType?
  var denyAllForTCFFromLayer: TCFDecisionUILayer?
  var denyAllForTCFUnsavedPurposeLIDecisions: [KotlinInt: KotlinBoolean]?
  var denyAllForTCFUnsavedVendorLIDecisions: [KotlinInt: KotlinBoolean]?
  var denyAllForTCFUnsavedServiceDecisions: [String: KotlinBoolean]?
  var denyAllForTCFResponse: [UsercentricsServiceConsent]?
  func denyAllForTCF(fromLayer: TCFDecisionUILayer, consentType: UsercentricsConsentType, unsavedPurposeLIDecisions: [KotlinInt: KotlinBoolean]?, unsavedVendorLIDecisions: [KotlinInt: KotlinBoolean]?, unsavedServiceDecisions: [String: KotlinBoolean]?) -> [UsercentricsServiceConsent] {
    self.denyAllForTCFConsentType = consentType
    self.denyAllForTCFFromLayer = fromLayer
    self.denyAllForTCFUnsavedPurposeLIDecisions = unsavedPurposeLIDecisions
    self.denyAllForTCFUnsavedVendorLIDecisions = unsavedVendorLIDecisions
    self.denyAllForTCFUnsavedServiceDecisions = unsavedServiceDecisions
    return denyAllForTCFResponse!
  }

  var denyAllConsentType: UsercentricsConsentType?
  var denyAllUnsavedServiceDecisions: [String: KotlinBoolean]?
  var denyAllResponse: [UsercentricsServiceConsent]?
  func denyAll(consentType: UsercentricsConsentType, unsavedServiceDecisions: [String: KotlinBoolean]?) -> [UsercentricsServiceConsent] {
    self.denyAllConsentType = consentType
    self.denyAllUnsavedServiceDecisions = unsavedServiceDecisions
    return denyAllResponse!
  }

  var saveDecisionsForTCFResponse: [UsercentricsServiceConsent]?
  func saveDecisionsForTCF(tcfDecisions: TCFUserDecisions, fromLayer: TCFDecisionUILayer, serviceDecisions: [UserDecision], consentType: UsercentricsConsentType) -> [UsercentricsServiceConsent] {
    return saveDecisionsForTCFResponse!
  }

  var saveDecisionsResponse: [UsercentricsServiceConsent]?
  func saveDecisions(decisions: [UserDecision], consentType: UsercentricsConsentType) -> [UsercentricsServiceConsent] {
    return saveDecisionsResponse!
  }

  var saveOptOutForCCPAResponse: [UsercentricsServiceConsent]?
  func saveOptOutForCCPA(isOptedOut: Bool, consentType: UsercentricsConsentType) -> [UsercentricsServiceConsent] {
    return saveOptOutForCCPAResponse!
  }

  var cmpId: Int32?
  func setCMPId(id: Int32) {
    self.cmpId = id
  }

  var variant: String?
  func setABTestingVariant(variant: String) {
    self.variant = variant
  }

  var showFirstLayerBannerSettings: BannerSettings?
  var loginClickedUrl: String?
  var subscribeClickedUrl: String?

  func showFirstLayer(bannerSettings: BannerSettings?,
                      onLoginClicked: @escaping (String?) -> Void,
                      onSubscribeClicked: @escaping (String?) -> Void,
                      dismissViewHandler: @escaping (UsercentricsConsentUserResponse) -> Void) {
    self.showFirstLayerBannerSettings = bannerSettings
    if let loginClickedUrl = loginClickedUrl {
      onLoginClicked(loginClickedUrl)
    }
    if let subscribeClickedUrl = subscribeClickedUrl {
      onSubscribeClicked(subscribeClickedUrl)
    }
    dismissViewHandler(UsercentricsConsentUserResponse(consents: [], controllerId: "", userInteraction: .acceptAll))
  }

  var showSecondLayerBannerSettings: BannerSettings?
  var showSecondLayerTab: SecondLayerTab?
  func showSecondLayer(bannerSettings: BannerSettings?, tab: SecondLayerTab?, dismissViewHandler: @escaping (UsercentricsConsentUserResponse) -> Void) {
    self.showSecondLayerBannerSettings = bannerSettings
    self.showSecondLayerTab = tab
    dismissViewHandler(UsercentricsConsentUserResponse(consents: [], controllerId: "", userInteraction: .acceptAll))
  }

  var trackCalls: Array<UsercentricsAnalyticsEventType> = []
  func track(event: UsercentricsAnalyticsEventType) {
    trackCalls.append(event)
  }
  
  func clearUserSession(onSuccess: @escaping ((UsercentricsReadyStatus) -> Void), onError: @escaping ((Error) -> Void)) {
  
    if let clearUserSessionSuccess = clearUserSessionSuccess {
      onSuccess(clearUserSessionSuccess)
    }

    if let clearUserSessionError = clearUserSessionError {
      onError(clearUserSessionError)
    }
  }

  var notifyLoginSuccessError: Error?
  func notifyLoginSuccess(onSuccess: @escaping (() -> Void), onError: @escaping ((Error) -> Void)) {
    if let notifyLoginSuccessError = notifyLoginSuccessError {
      onError(notifyLoginSuccessError)
      return
    }
    onSuccess()
  }

  var notifySubscribeSuccessError: Error?
  func notifySubscribeSuccess(onSuccess: @escaping (() -> Void), onError: @escaping ((Error) -> Void)) {
    if let notifySubscribeSuccessError = notifySubscribeSuccessError {
      onError(notifySubscribeSuccessError)
      return
    }
    onSuccess()
  }

  var notifySubscriptionLapsedError: Error?
  func notifySubscriptionLapsed(onSuccess: @escaping (() -> Void), onError: @escaping ((Error) -> Void)) {
    if let notifySubscriptionLapsedError = notifySubscriptionLapsedError {
      onError(notifySubscriptionLapsedError)
      return
    }
    onSuccess()
  }

  var setAgeSignalRequests: [AgeSignalRequest] = []
  var setAgeSignalDecision: UsercentricsAgeSignalDecision?
  var setAgeSignalError: Error?
  func setAgeSignal(request: AgeSignalRequest, onSuccess: @escaping ((UsercentricsAgeSignalDecision) -> Void), onError: @escaping ((Error) -> Void)) {
    setAgeSignalRequests.append(request)
    if let setAgeSignalError = setAgeSignalError {
      onError(setAgeSignalError)
      return
    }
    onSuccess(setAgeSignalDecision!)
  }
}
