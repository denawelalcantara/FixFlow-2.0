package com.example.data.local.entity

enum class UserRole(val dbValue: String, val displayLabel: String) {
    REQUESTER("REQUESTER", "Solicitante"),
    SERVICE_PROVIDER("SERVICE_PROVIDER", "Prestador");

    companion object {
        fun fromDb(value: String): UserRole =
            entries.firstOrNull { it.dbValue == value } ?: REQUESTER
    }
}

enum class RequestStatus(val dbValue: String, val displayLabel: String) {
    PENDING("PENDING", "Pendiente"),
    ACCEPTED("ACCEPTED", "Aceptada"),
    IN_PROGRESS("IN_PROGRESS", "En progreso"),
    COMPLETED("COMPLETED", "Completada"),
    REJECTED("REJECTED", "Rechazada"),
    CANCELLED("CANCELLED", "Cancelada");

    val isTerminal: Boolean
        get() = this == COMPLETED || this == REJECTED || this == CANCELLED

    companion object {
        fun fromDb(value: String): RequestStatus =
            entries.firstOrNull { it.dbValue == value } ?: PENDING
    }
}

enum class RequestAction {
    CANCEL,
    ACCEPT,
    REJECT,
    START,
    COMPLETE
}

enum class PaymentMethod(
    val dbValue: String,
    val title: String,
    val subtitle: String
) {
    CASH(
        dbValue = "CASH",
        title = "Efectivo",
        subtitle = "Entrega el monto directamente al técnico al concluir el trabajo."
    ),
    BANK_TRANSFER(
        dbValue = "BANK_TRANSFER",
        title = "Transferencia bancaria",
        subtitle = "Transfiere a la cuenta del prestador y registra tu número de referencia."
    ),
    CARD(
        dbValue = "CARD",
        title = "Tarjeta de débito o crédito",
        subtitle = "Pago electrónico con tarjeta Visa / Mastercard mediante referencia."
    );

    companion object {
        fun fromDb(value: String?): PaymentMethod? =
            entries.firstOrNull { it.dbValue == value }
    }
}

enum class PaymentStatus(val dbValue: String, val displayLabel: String) {
    UNPAID("UNPAID", "Pendiente de pago"),
    SUBMITTED("SUBMITTED", "Por confirmar"),
    CONFIRMED("CONFIRMED", "Pago confirmado");

    companion object {
        fun fromDb(value: String?): PaymentStatus =
            entries.firstOrNull { it.dbValue == value } ?: UNPAID
    }
}

enum class ServiceCategory(val label: String) {
    CLIMATIZACION("Climatización"),
    ELECTRICIDAD("Electricidad"),
    COMPUTO("Cómputo"),
    PLOMERIA("Plomería"),
    ELECTRODOMESTICOS("Electrodomésticos");

    companion object {
        val allLabels: List<String> = entries.map { it.label }
    }
}
