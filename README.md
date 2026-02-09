# Autonomous Insurance Claims Processing Agent

Automated FNOL (First Notice of Loss) document processing agent that extracts key fields, identifies missing data, classifies claims, and routes them to appropriate workflows.

## Quick Start

```bash
cd c:\Users\vamsh\synapxassignment
mvn clean install
mvn spring-boot:run
```

App runs on `http://localhost:8080`

## API Endpoints

### 1. Process Text Document
**POST** `/api/claims/process/text`
```bash
curl -X POST http://localhost:8080/api/claims/process/text \
  -H "Content-Type: text/plain" \
  -d @samples/FNOL_Sample_1.txt
```

### 2. Process File Upload
**POST** `/api/claims/process/file`
```bash
curl -X POST http://localhost:8080/api/claims/process/file \
  -F "file=@samples/FNOL_Sample_1.txt"
```

### 3. Get Sample Document
**GET** `/api/claims/sample`
```bash
curl http://localhost:8080/api/claims/sample
```

### 4. Health Check
**GET** `/api/claims/health`
```bash
curl http://localhost:8080/api/claims/health
```

## Response Format

```json
{
  "extractedFields": {
    "policyInfo": {
      "policyNumber": "POL-2024-001234",
      "policyholderName": "John Smith",
      "effectiveDateStart": "01/01/2024",
      "effectiveDateEnd": "31/12/2024"
    },
    "incidentInfo": {
      "date": "15/01/2025",
      "time": "14:30",
      "location": "123 Main Street, London, UK",
      "description": "Vehicle collision..."
    },
    "involvedParties": {
      "claimant": "John Smith",
      "claimantContact": "07700555555",
      "thirdParties": ["ABC Motors Ltd"],
      "thirdPartyContact": "020-1234-5678"
    },
    "assetDetails": {
      "assetType": "Vehicle",
      "assetId": "REG123ABC",
      "estimatedDamage": "8,500.00",
      "damageAmount": "8500.0"
    },
    "claimType": "Motor",
    "attachments": "Photographs, Police report",
    "initialEstimate": "8,500.00"
  },
  "missingFields": [],
  "recommendedRoute": "Fast-track",
  "reasoning": "Estimated damage (£8,500.00) is below £25,000 threshold - eligible for fast-track processing.",
  "flags": []
}
```

## Routing Rules

- **Fast-track**: Estimated damage < £25,000
- **Manual Review**: Any mandatory field missing
- **Specialist Queue**: Claim type = injury
- **Investigation Flag**: Description contains fraud keywords (fraud, inconsistent, staged, suspicious, doubt, fabricated, false)

## Sample FNOL Documents

1. **FNOL_Sample_1.txt** - Standard motor claim (fast-track)
2. **FNOL_Sample_2_MissingFields.txt** - Missing fields (manual review)
3. **FNOL_Sample_3_Injury.txt** - Injury claim (specialist queue)
4. **FNOL_Sample_4_FraudFlag.txt** - Fraud indicators (investigation)

## Fields Extracted

**Policy Info**: Policy Number, Policyholder Name, Effective Dates
**Incident Info**: Date, Time, Location, Description
**Involved Parties**: Claimant, Contact Details, Third Parties
**Asset Details**: Asset Type, Asset ID, Estimated Damage
**Claim Info**: Claim Type, Attachments, Initial Estimate

## Technologies

- Java 17
- Spring Boot 4.0.2
- Apache PDFBox 3.0.0 (PDF extraction)
- Jackson (JSON)
- Lombok (Boilerplate reduction)
- Maven

