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
