package com.ims.app.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ims.app.data.model.LeaveStatus
import com.ims.app.data.model.PayrollStatus

@Composable
fun LeaveStatusChip(status: LeaveStatus) {
    val (bgColor, textColor, label) = when (status) {
        LeaveStatus.PENDING_HOD -> Triple(Color(0xFFFFF3E0), Color(0xFFE65100), "Pending HOD")
        LeaveStatus.PENDING_DEAN -> Triple(Color(0xFFFFF8E1), Color(0xFFF57F17), "Pending Dean")
        LeaveStatus.APPROVED -> Triple(Color(0xFFE8F5E9), Color(0xFF2E7D32), "Approved")
        LeaveStatus.REJECTED -> Triple(Color(0xFFFFEBEE), Color(0xFFC62828), "Rejected")
    }

    Surface(
        shape = MaterialTheme.shapes.small,
        color = bgColor,
        modifier = Modifier.padding(2.dp)
    ) {
        Text(
            text = label,
            color = textColor,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun PayrollStatusChip(status: PayrollStatus) {
    val (bgColor, textColor, label) = when (status) {
        PayrollStatus.PENDING -> Triple(Color(0xFFFFF3E0), Color(0xFFE65100), "Pending")
        PayrollStatus.APPROVED -> Triple(Color(0xFFE8F5E9), Color(0xFF2E7D32), "Approved")
        PayrollStatus.REJECTED -> Triple(Color(0xFFFFEBEE), Color(0xFFC62828), "Rejected")
    }

    Surface(
        shape = MaterialTheme.shapes.small,
        color = bgColor,
        modifier = Modifier.padding(2.dp)
    ) {
        Text(
            text = label,
            color = textColor,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}
