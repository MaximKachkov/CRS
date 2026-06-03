# CRSproject

Course Recovery System desktop application built with Java Swing and Maven.

## Requirements

- JDK 25 or newer

The repository includes Maven Wrapper, so Maven does not need to be installed separately.

## Build

```powershell
.\mvnw.cmd clean package
```

## Run GUI

```powershell
.\mvnw.cmd -Dexec.mainClass=com.mycompany.crsproject.ui.GuiMain exec:java
```

Default demo logins after first run:

- `admin` / `admin123`
- `courseadmin` / `ca123`
- `officer` / `ao123`
- `instructor1` / `ins123`
- `instructor2` / `ins123`

## Email Configuration

Email sending is optional. To enable SMTP without committing secrets, set environment variables before running:

```powershell
$env:CRS_MAIL_FROM="your-email@gmail.com"
$env:CRS_MAIL_USERNAME="your-email@gmail.com"
$env:CRS_MAIL_PASSWORD="your-app-password"
```

Optional SMTP overrides:

- `CRS_MAIL_SMTP_HOST`
- `CRS_MAIL_SMTP_PORT`
- `CRS_MAIL_SMTP_AUTH`
- `CRS_MAIL_SMTP_STARTTLS_ENABLE`
