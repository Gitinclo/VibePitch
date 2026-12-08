package com.gitinclo.vibepitch.data.repository

import com.gitinclo.vibepitch.data.model.BusinessAccountProfile
import com.gitinclo.vibepitch.data.model.CapturedLead
import com.gitinclo.vibepitch.data.model.PlaybookTask
import com.gitinclo.vibepitch.data.model.ProspectProfile
import com.gitinclo.vibepitch.domain.InputBoundsValidator
import com.gitinclo.vibepitch.security.Aes256GcmCryptoEngine
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FieldValue

/**
 * Encodes, sanitizes, and encrypts/decrypts sensitive owner-scoped PII fields
 * stored in Cloud Firestore subcollections using collection-bound AAD.
 */
internal object FirestorePiiFieldCodec {

    fun buildCollectionAad(userId: String, collection: String): String =
        "users/$userId/$collection"

    fun buildBusinessProfilePayload(
        uid: String,
        profile: BusinessAccountProfile,
        existingCreatedAt: Timestamp?
    ): Map<String, Any> {
        val profileAad = buildCollectionAad(uid, "businessProfile")
        val sanitizedEmail = profile.businessEmail.trim().take(120)
        val sanitizedPhone = profile.businessPhone.trim().take(40)
        return mapOf(
            "userId" to uid,
            "agencyName" to InputBoundsValidator.sanitizeBusinessName(profile.agencyName).ifBlank { "My VibePitch Studio" },
            "ownerName" to InputBoundsValidator.sanitizeContactName(profile.ownerName).ifBlank { "Owner" },
            "businessEmail" to Aes256GcmCryptoEngine.encryptFieldIfNotEmpty(sanitizedEmail, profileAad),
            "businessPhone" to Aes256GcmCryptoEngine.encryptFieldIfNotEmpty(sanitizedPhone, profileAad),
            "primaryNicheKey" to profile.primaryNicheKey,
            "websiteUrl" to profile.websiteUrl.trim().take(200),
            "upgradedFromGuest" to profile.upgradedFromGuest,
            "createdAt" to (existingCreatedAt ?: FieldValue.serverTimestamp()),
            "updatedAt" to FieldValue.serverTimestamp()
        )
    }

    fun buildProspectCreatePayload(uid: String, prospect: ProspectProfile): Map<String, Any> {
        val prospectsAad = buildCollectionAad(uid, "prospects")
        val cleanContactName = InputBoundsValidator.sanitizeContactName(prospect.contactName)
        val cleanGapNote = InputBoundsValidator.sanitizeWebsiteGapNote(prospect.websiteGapNote)
        return mapOf(
            "userId" to uid,
            "businessName" to InputBoundsValidator.sanitizeBusinessName(prospect.businessName).ifBlank { "Local Prospect" },
            "contactName" to Aes256GcmCryptoEngine.encryptFieldIfNotEmpty(cleanContactName, prospectsAad),
            "nicheKey" to prospect.nicheKey,
            "websiteGapNote" to Aes256GcmCryptoEngine.encryptFieldIfNotEmpty(cleanGapNote, prospectsAad),
            "brandColorHex" to prospect.brandColorHex.trim().take(12),
            "tagline" to InputBoundsValidator.sanitizeTagline(prospect.tagline),
            "depositPercent" to InputBoundsValidator.clampDepositPercentLong(prospect.depositPercent),
            "setupFeeOffer" to InputBoundsValidator.clampSetupFeeOfferLong(prospect.setupFeeOffer),
            "monthlyRetainerOffer" to InputBoundsValidator.clampMonthlyRetainerOfferLong(prospect.monthlyRetainerOffer),
            "stage" to prospect.stage,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
    }

    fun buildProspectUpdatePayload(uid: String, prospect: ProspectProfile): Map<String, Any> {
        val prospectsAad = buildCollectionAad(uid, "prospects")
        val cleanContactName = InputBoundsValidator.sanitizeContactName(prospect.contactName)
        val cleanGapNote = InputBoundsValidator.sanitizeWebsiteGapNote(prospect.websiteGapNote)
        return mapOf(
            "businessName" to InputBoundsValidator.sanitizeBusinessName(prospect.businessName),
            "contactName" to Aes256GcmCryptoEngine.encryptFieldIfNotEmpty(cleanContactName, prospectsAad),
            "nicheKey" to prospect.nicheKey,
            "websiteGapNote" to Aes256GcmCryptoEngine.encryptFieldIfNotEmpty(cleanGapNote, prospectsAad),
            "brandColorHex" to prospect.brandColorHex.trim().take(12),
            "tagline" to InputBoundsValidator.sanitizeTagline(prospect.tagline),
            "depositPercent" to InputBoundsValidator.clampDepositPercentLong(prospect.depositPercent),
            "setupFeeOffer" to InputBoundsValidator.clampSetupFeeOfferLong(prospect.setupFeeOffer),
            "monthlyRetainerOffer" to InputBoundsValidator.clampMonthlyRetainerOfferLong(prospect.monthlyRetainerOffer),
            "stage" to prospect.stage,
            "updatedAt" to FieldValue.serverTimestamp()
        )
    }

    fun buildLeadCreatePayload(uid: String, lead: CapturedLead): Map<String, Any> {
        val leadsAad = buildCollectionAad(uid, "leads")
        val cleanCustomerName = InputBoundsValidator.sanitizeContactName(lead.customerName).ifBlank { "Client" }
        val cleanCustomerPhone = lead.customerPhone.trim().take(40).ifBlank { "N/A" }
        val cleanCustomerEmail = lead.customerEmail.trim().take(120)
        val cleanNotes = InputBoundsValidator.sanitizeNotes(lead.notes)
        return mapOf(
            "userId" to uid,
            "prospectId" to lead.prospectId.take(128),
            "prospectBusinessName" to InputBoundsValidator.sanitizeBusinessName(lead.prospectBusinessName).ifBlank { "Local Demo Business" },
            "nicheKey" to lead.nicheKey,
            "customerName" to Aes256GcmCryptoEngine.encryptFieldIfNotEmpty(cleanCustomerName, leadsAad),
            "customerPhone" to Aes256GcmCryptoEngine.encryptFieldIfNotEmpty(cleanCustomerPhone, leadsAad),
            "customerEmail" to Aes256GcmCryptoEngine.encryptFieldIfNotEmpty(cleanCustomerEmail, leadsAad),
            "preferredDate" to lead.preferredDate.trim().take(80),
            "selectedServiceName" to lead.selectedServiceName.trim().take(120),
            "selectedAddOns" to lead.selectedAddOns.trim().take(300),
            "unitQuantity" to lead.unitQuantity.coerceIn(1L, 100000L),
            "estimatedTotal" to lead.estimatedTotal.coerceIn(0L, 1000000L),
            "depositAmount" to lead.depositAmount.coerceIn(0L, 1000000L),
            "notes" to Aes256GcmCryptoEngine.encryptFieldIfNotEmpty(cleanNotes, leadsAad),
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
    }

    fun buildPlaybookTaskPayload(
        uid: String,
        task: PlaybookTask,
        enforceLimits: Boolean
    ): Map<String, Any> = mapOf(
        "userId" to uid,
        "dayRange" to if (enforceLimits) task.dayRange.take(40) else task.dayRange,
        "stepNumber" to if (enforceLimits) task.stepNumber.coerceIn(1L, 20L) else task.stepNumber,
        "title" to if (enforceLimits) task.title.take(140) else task.title,
        "description" to if (enforceLimits) task.description.take(400) else task.description,
        "proTip" to if (enforceLimits) task.proTip.take(300) else task.proTip,
        "isCompleted" to task.isCompleted,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    fun decryptBusinessProfile(
        profile: BusinessAccountProfile,
        aad: String
    ): BusinessAccountProfile = profile.copy(
        businessEmail = Aes256GcmCryptoEngine.decryptFieldOrPlaintext(profile.businessEmail, aad),
        businessPhone = Aes256GcmCryptoEngine.decryptFieldOrPlaintext(profile.businessPhone, aad)
    )

    fun decryptProspect(
        prospect: ProspectProfile,
        aad: String
    ): ProspectProfile = prospect.copy(
        contactName = Aes256GcmCryptoEngine.decryptFieldOrPlaintext(prospect.contactName, aad),
        websiteGapNote = Aes256GcmCryptoEngine.decryptFieldOrPlaintext(prospect.websiteGapNote, aad)
    )

    fun decryptLead(
        lead: CapturedLead,
        aad: String
    ): CapturedLead = lead.copy(
        customerName = Aes256GcmCryptoEngine.decryptFieldOrPlaintext(lead.customerName, aad),
        customerPhone = Aes256GcmCryptoEngine.decryptFieldOrPlaintext(lead.customerPhone, aad),
        customerEmail = Aes256GcmCryptoEngine.decryptFieldOrPlaintext(lead.customerEmail, aad),
        notes = Aes256GcmCryptoEngine.decryptFieldOrPlaintext(lead.notes, aad)
    )
}
