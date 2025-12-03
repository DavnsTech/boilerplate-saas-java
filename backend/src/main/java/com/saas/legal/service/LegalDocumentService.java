package com.saas.legal.service;

import com.saas.legal.dto.LegalDocumentDto;
import com.saas.legal.dto.LegalGeneratorRequest;
import com.saas.legal.entity.LegalDocument;
import com.saas.legal.repository.LegalDocumentRepository;
import com.saas.core.exception.ApiException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class LegalDocumentService {

    private final LegalDocumentRepository documentRepository;

    public LegalDocumentService(LegalDocumentRepository documentRepository) {
        this.documentRepository = documentRepository;
    }

    public List<LegalDocument> getActiveDocuments(Long tenantId) {
        if (tenantId == null) {
            return documentRepository.findByTenantIdIsNullAndIsActive(true);
        }
        return documentRepository.findByTenantIdAndIsActiveOrderByTypeAsc(tenantId, true);
    }

    public LegalDocument getDocument(Long tenantId, LegalDocument.DocumentType type) {
        return documentRepository.findByTenantIdAndTypeAndIsActive(tenantId, type, true)
                .or(() -> documentRepository.findByTenantIdAndTypeAndIsActive(null, type, true))
                .orElseThrow(() -> ApiException.notFound("Legal document not found"));
    }

    @Transactional
    public LegalDocument generateDocument(Long tenantId, LegalGeneratorRequest request) {
        LegalDocument existing = documentRepository.findByTenantIdAndType(tenantId, request.type()).orElse(null);

        LegalDocument doc;
        if (existing != null) {
            doc = existing;
            doc.setVersionNumber(doc.getVersionNumber() + 1);
        } else {
            doc = new LegalDocument();
            doc.setTenantId(tenantId);
            doc.setType(request.type());
        }

        doc.setTitle(getDefaultTitle(request.type()));
        doc.setContent(generateContent(request));
        doc.setEffectiveDate(LocalDateTime.now());
        doc.setIsActive(true);

        return documentRepository.save(doc);
    }

    @Transactional
    public LegalDocument updateDocument(Long id, LegalDocumentDto dto) {
        LegalDocument doc = documentRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Document not found"));

        doc.setTitle(dto.title());
        doc.setContent(dto.content());
        doc.setVersionNumber(doc.getVersionNumber() + 1);
        if (dto.contentI18n() != null) {
            doc.setContentI18n(dto.contentI18n());
        }

        return documentRepository.save(doc);
    }

    private String getDefaultTitle(LegalDocument.DocumentType type) {
        return switch (type) {
            case PRIVACY_POLICY -> "Privacy Policy";
            case TERMS_OF_SERVICE -> "Terms of Service";
            case COOKIE_POLICY -> "Cookie Policy";
            case GDPR_NOTICE -> "GDPR Notice";
            case DATA_PROCESSING_AGREEMENT -> "Data Processing Agreement";
            case ACCEPTABLE_USE -> "Acceptable Use Policy";
        };
    }

    private String generateContent(LegalGeneratorRequest req) {
        String template = switch (req.type()) {
            case PRIVACY_POLICY -> generatePrivacyPolicy(req);
            case TERMS_OF_SERVICE -> generateTermsOfService(req);
            case COOKIE_POLICY -> generateCookiePolicy(req);
            case GDPR_NOTICE -> generateGdprNotice(req);
            case DATA_PROCESSING_AGREEMENT -> generateDpa(req);
            case ACCEPTABLE_USE -> generateAcceptableUse(req);
        };
        return template;
    }

    private String generatePrivacyPolicy(LegalGeneratorRequest req) {
        return String.format("""
            <h1>Privacy Policy</h1>
            <p><strong>Last updated:</strong> %s</p>
            
            <h2>1. Introduction</h2>
            <p>%s ("we", "us", or "our") operates %s. This page informs you of our policies regarding the collection, use, and disclosure of Personal Information.</p>
            
            <h2>2. Information Collection</h2>
            <p>We collect several types of information for various purposes to provide and improve our service to you.</p>
            <ul>
                <li>Personal Data: email address, name, phone number</li>
                <li>Usage Data: IP address, browser type, pages visited</li>
            </ul>
            
            <h2>3. GDPR Rights (EU Users)</h2>
            <p>If you are a resident of the European Economic Area, you have certain data protection rights:</p>
            <ul>
                <li>Right to access your personal data</li>
                <li>Right to rectification</li>
                <li>Right to erasure</li>
                <li>Right to data portability</li>
                <li>Right to object to processing</li>
            </ul>
            
            <h2>4. Data Retention</h2>
            <p>We will retain your personal data only for as long as necessary for the purposes set out in this policy.</p>
            
            <h2>5. Contact Us</h2>
            <p>For any questions about this Privacy Policy, please contact us at: %s</p>
            """,
            LocalDateTime.now().toLocalDate(),
            req.companyName(),
            req.websiteUrl(),
            req.contactEmail()
        );
    }

    private String generateTermsOfService(LegalGeneratorRequest req) {
        return String.format("""
            <h1>Terms of Service</h1>
            <p><strong>Last updated:</strong> %s</p>
            
            <h2>1. Agreement to Terms</h2>
            <p>By accessing %s, you agree to be bound by these Terms of Service.</p>
            
            <h2>2. Use License</h2>
            <p>Permission is granted to temporarily use the services for personal, non-commercial transitory viewing only.</p>
            
            <h2>3. User Accounts</h2>
            <p>You are responsible for maintaining the confidentiality of your account and password.</p>
            
            <h2>4. Limitation of Liability</h2>
            <p>%s shall not be liable for any indirect, incidental, special, consequential or punitive damages.</p>
            
            <h2>5. Governing Law</h2>
            <p>These Terms shall be governed by the laws of %s.</p>
            
            <h2>6. Contact</h2>
            <p>Questions about the Terms of Service should be sent to: %s</p>
            """,
            LocalDateTime.now().toLocalDate(),
            req.websiteUrl(),
            req.companyName(),
            req.jurisdiction() != null ? req.jurisdiction() : "European Union",
            req.contactEmail()
        );
    }

    private String generateCookiePolicy(LegalGeneratorRequest req) {
        return String.format("""
            <h1>Cookie Policy</h1>
            <p><strong>Last updated:</strong> %s</p>
            
            <h2>What Are Cookies</h2>
            <p>Cookies are small text files stored on your device when you visit our website.</p>
            
            <h2>How We Use Cookies</h2>
            <ul>
                <li>Essential cookies: Required for the website to function</li>
                <li>Analytics cookies: Help us understand how visitors interact with our website</li>
                <li>Preference cookies: Remember your settings and preferences</li>
            </ul>
            
            <h2>Managing Cookies</h2>
            <p>You can control cookies through your browser settings.</p>
            
            <h2>Contact</h2>
            <p>For questions about our Cookie Policy: %s</p>
            """,
            LocalDateTime.now().toLocalDate(),
            req.contactEmail()
        );
    }

    private String generateGdprNotice(LegalGeneratorRequest req) {
        return String.format("""
            <h1>GDPR Notice</h1>
            <p><strong>Data Controller:</strong> %s</p>
            <p><strong>Contact:</strong> %s</p>
            
            <h2>Your Rights Under GDPR</h2>
            <p>As a data subject in the EU, you have the following rights:</p>
            <ul>
                <li>Right to be informed</li>
                <li>Right of access</li>
                <li>Right to rectification</li>
                <li>Right to erasure ('right to be forgotten')</li>
                <li>Right to restrict processing</li>
                <li>Right to data portability</li>
                <li>Right to object</li>
                <li>Rights related to automated decision making and profiling</li>
            </ul>
            
            <h2>How to Exercise Your Rights</h2>
            <p>To exercise any of these rights, please contact us at: %s</p>
            """,
            req.companyName(),
            req.contactEmail(),
            req.contactEmail()
        );
    }

    private String generateDpa(LegalGeneratorRequest req) {
        return String.format("""
            <h1>Data Processing Agreement</h1>
            <p><strong>Between:</strong> %s (Processor) and the Customer (Controller)</p>
            <p><strong>Effective Date:</strong> %s</p>
            
            <h2>1. Scope</h2>
            <p>This DPA applies to all processing of personal data by the Processor on behalf of the Controller.</p>
            
            <h2>2. Processing Instructions</h2>
            <p>The Processor shall only process personal data on documented instructions from the Controller.</p>
            
            <h2>3. Security Measures</h2>
            <p>The Processor implements appropriate technical and organizational measures.</p>
            
            <h2>4. Sub-processors</h2>
            <p>The Processor may engage sub-processors with prior written consent of the Controller.</p>
            
            <h2>5. Data Subject Rights</h2>
            <p>The Processor shall assist the Controller in responding to data subject requests.</p>
            """,
            req.companyName(),
            LocalDateTime.now().toLocalDate()
        );
    }

    private String generateAcceptableUse(LegalGeneratorRequest req) {
        return String.format("""
            <h1>Acceptable Use Policy</h1>
            <p><strong>Last updated:</strong> %s</p>
            
            <h2>Prohibited Activities</h2>
            <p>When using %s, you may not:</p>
            <ul>
                <li>Violate any applicable laws or regulations</li>
                <li>Infringe upon intellectual property rights</li>
                <li>Transmit malware or harmful code</li>
                <li>Attempt unauthorized access to systems</li>
                <li>Harass, abuse, or harm other users</li>
                <li>Send spam or unsolicited communications</li>
            </ul>
            
            <h2>Enforcement</h2>
            <p>Violations may result in suspension or termination of access.</p>
            """,
            LocalDateTime.now().toLocalDate(),
            req.websiteUrl()
        );
    }
}

