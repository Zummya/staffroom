package com.ims.app.data.model

enum class Role {
    EMPLOYEE, HOD, DEAN, ACADS_ADMIN
}

enum class LeaveStatus {
    PENDING_HOD, PENDING_DEAN, APPROVED, REJECTED
}

enum class PayrollStatus {
    PENDING, APPROVED, REJECTED
}

enum class EmploymentStatus {
    APPLICANT, ACTIVE, SUSPENDED, EXITED
}

enum class InputType {
    TEXT, NUMBER, DATE, DROPDOWN
}

enum class FormType {
    ADMISSION, PAYROLL
}

enum class ReactionType {
    LIKE, DISLIKE
}
