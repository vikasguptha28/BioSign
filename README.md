# BioSign – Biometric Digital Signature System

A secure digital signature and PDF document verification platform developed using Java and Spring Boot.

## 🚀 Features

- User registration and login.
- JWT authentication and BCrypt password hashing.
- Biometric record management.
- Generate and manage five signature styles.
- Upload and preview PDF documents.
- Click-based signature placement.
- Quick Sign functionality.
- Generate signed PDFs.
- Add BioSign metadata.
- SHA-256-based document integrity checks.
- Signed document verification.

## 🛠️ Tech Stack

- **Backend:** Java, Spring Boot, Spring MVC
- **Security:** Spring Security, JWT, BCrypt
- **Database:** MySQL, Hibernate, JPA
- **PDF Processing:** Apache PDFBox, PDF.js
- **Hashing:** SHA-256
- **Frontend:** HTML, CSS, JavaScript
- **Tools:** Maven, Git, GitHub, Postman

## ⚙️ Installation

**1. Clone the repository**

```bash
git clone https://github.com/vikasguptha28/BioSign.git
cd BioSign
```

**2. Create MySQL database**

```sql
CREATE DATABASE biosign;
```

**3. Configure database credentials**

Update `src/main/resources/application.properties` with your MySQL credentials and JWT configuration. Keep secrets outside GitHub.

**4. Build and run**

```bash
mvn clean install
mvn spring-boot:run
```

**5. Open the application**

`http://localhost:8080`

## 🔄 Workflow

1. Register and log in.
2. Manage biometric records and select a signature.
3. Upload and preview a PDF.
4. Place the signature or use Quick Sign.
5. Generate and download the signed PDF.
6. Upload the document for verification.

## 🔮 Future Enhancements

- Physical fingerprint scanner integration.
- RSA-based digital signatures.
- Digital certificate validation.
- Multi-factor authentication.
- Cloud deployment.

*Note: The current biometric implementation is software-based. Document verification uses metadata and hash-based checks, not full cryptographic signature verification.*

## 👨‍💻 Author

**Sai Vikas**

GitHub: https://github.com/vikasguptha28

**Project:** https://github.com/vikasguptha28/BioSign

---

**BioSign – Simplifying Digital Signatures and Document Verification.**
