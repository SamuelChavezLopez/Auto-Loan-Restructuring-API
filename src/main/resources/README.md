Auto Loan Restructuring API
Microservicio de Evaluación de Reestructura de Crédito Automotriz
Versión: 1.0.0
Tecnologías: Java 17 · Spring Boot 3 · Maven · YAML Config · RFC7807 Error Handling
📌 Descripción del Proyecto
Este microservicio implementa el cálculo de reestructura de créditos automotrices para evaluar:
Mensualidad con compromiso de pago
Saldo después del compromiso
Monto seguro total
Monto a reestructurar
Cálculo de mensualidad normal (9% por configuración o matriz)
Cálculo mensualidad con tasa cero (0.01%) cuando aplica
Validación de reglas por matriz de plazos (según remaining_term)
Respuesta compatible con OpenAPI y documento funcional
Toda la lógica de negocio está basada en:
Evaluate Auto Loan Restructuring Rules.xlsx
auto-loan-us.md
auto_loan_api.txt (OpenAPI 3.0)
📂 Estructura del Proyecto
Not Supported Language -23 Lines
auto-loan-restructuring/
├── pom.xml
├── src
│   └── main
│       ├── java/com/autoloan
│       │   ├── AutoLoanApplication.java
│       │   ├── config/AutoLoanConfig.java
│       │   ├── controller/AutoLoanController.java
│       │   ├── validator/AutoLoanValidator.java
│       │   ├── service/
│       │   │    ├── CalculationService.java
│       │   │    └── AutoLoanService.java
│       │   ├── exception/
│       │   │    ├── BusinessException.java
│       │   │    └── RestExceptionHandler.java
│       │   └── model/
│       │        ├── EvaluateRequest.java
│       │        ├── EvaluateResponse.java
│       │        └── ErrorResponse.java
│       └── resources
│           ├── application.yml
│           └── auto-loan-rules.yml
└── README.md




🔧 Requerimientos previos
Java 17+
Maven 3.8+
Puerto 8080 disponible (configurable)
Opcional: Docker / Kubernetes
🚀 Cómo ejecutar el microservicio
1. Clonar el repositorio
Not Supported Language -2 Lines
git clone https://github.com/mi-org/auto-loan-restructuring.git
cd auto-loan-restructuring


2. Compilar
Not Supported Language -1 Line
mvn clean install


3. Ejecutar
Not Supported Language -1 Line
mvn spring-boot:run


El servicio iniciará en:
Not Supported Language -1 Line
http://localhost:8080/v1/product/credit-facility/auto-loan/restructuring


📘 Endpoint Principal
POST /evaluate
URL completa:
Not Supported Language -1 Line
/v1/product/credit-facility/auto-loan/restructuring/evaluate


Headers obligatorios:
Not Supported Language -8 Lines
x-b3-traceid
x-b3-spanid
x-channel-id
sub-channel-id
x-originating-appl-code
x-country-code
x-api-version
x-user-context


📤 Ejemplo de Request
Not Supported Language -19 Lines
{
  "outstanding_balance": {
    "amount": "42820.17",
    "currency": "mxn"
  },
  "interest_rate": "15.00",
  "tenor_months": 12,
  "remaining_term": 7,
  "is_zero_rate": "Y",
  "payment_commitment": {
    "amount": "10000.00",
    "currency": "mxn",
    "date": "2026-04-28"
  },
  "insurance": {
    "amount": "24580.00",
    "currency": "mxn"
  }
}




📥 Ejemplo de Respuesta Exitosa (200)
Not Supported Language -31 Lines
{
  "status": "OK",
  "code": "200",
  "message": "Records retrieved successfully",
  "data": {
    "evaluate_wo_pay_comm": {
      "outstanding_balance": { "amount": "0.00", "currency": "mxn" },
      "monthly_installment": { "amount": "0.00", "currency": "mxn" },
      "tenor_months": "0"
    },
    "evaluate_w_pay_comm": {
      "payment_commitment": {
        "amount": "10000.00",
        "currency": "mxn"
      },
      "monthly_installment": {
        "amount": "57400.17",
        "currency": "mxn"
      },
      "outstanding_balance": {
        "amount": "4783.35",
        "currency": "mxn"
      },
      "tenor_months": "12",
      "rate_zero": {
        "pay_term_1_to_6": "2762.36",
        "currency": "mxn"
      }
    }
  }
}




❌ Ejemplo de Error (400 - Validación)
Not Supported Language -15 Lines
{
  "type": "about:blank",
  "title": "Error de validación",
  "status": 400,
  "detail": "payment_commitment.amount must be greater than 0",
  "instance": "",
  "traceId": "cfa22b8a-9fc3-42d3-a73f-5a4dff79177a",
  "timestamp": "2026-04-10T01:10:00.000Z",
  "errors": [
    {
      "value": "1",
      "description": "Bad Request"
    }
  ]
}




⚙️ Configuración del Archivo YAML (Reglas)
Toda la lógica de negocio se carga desde:
📄 auto-loan-rules.yml
Ejemplo:
Not Supported Language -5 Lines
auto-loan:
  interest-rate-default: 9.00
  zero-rate: 0.01
  decimals-out: 2
  rounding-method: TRUNCATE


Incluye matriz de plazos para remaining_term con:
• tasas
• plazos permitidos
• rangos
🧠 Motor de Cálculo
El cálculo sigue exactamente el documento funcional:
• Tasa mensual
• (TASA/100)/360*30.5
• Monto Ree
• Mensualidad = Numerador / Denominador
• Truncado a 2 decimales
• Cálculo adicional 0.01% si aplica

🧪 Pruebas recomendadas
remaining_term = 1 a 6 → probar todos los plazos
remaining_term = 19 a 36 → plazos restringidos
payment_commitment = 0 → debe arrojar 400
is_zero_rate = Y → debe incluir rate_zero