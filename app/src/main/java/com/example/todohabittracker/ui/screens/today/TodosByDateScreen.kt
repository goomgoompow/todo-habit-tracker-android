package com.example.todohabittracker.ui.screens.today

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.todohabittracker.data.model.TodoItem
import com.example.todohabittracker.data.repo.TodoRepository
import com.example.todohabittracker.ui.AppViewModelFactories
import com.example.todohabittracker.util.DateUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodosByDateScreen(
    repository: TodoRepository,
    dateEpochDay: Long,
    onOpenDate: (Long) -> Unit,
    contentPadding: PaddingValues,
) {
    val vm: TodosByDateViewModel = viewModel(
        factory = AppViewModelFactories.todosByDate(repository, dateEpochDay),
    )
    val ui by vm.uiState.collectAsState()

    var addDialogOpen by remember { mutableStateOf(false) }
    var editTarget by remember { mutableStateOf<TodoItem?>(null) }
    var datePickerOpen by remember { mutableStateOf(false) }

    // If we ever recompose with a different date, force dialogs closed.
    LaunchedEffect(dateEpochDay) {
        addDialogOpen = false
        editTarget = null
    }

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = { onOpenDate(dateEpochDay - 1) }) {
                        Icon(
                            imageVector = Icons.Filled.ChevronLeft,
                            contentDescription = "이전 날짜",
                        )
                    }
                },
                title = {
                    Column {
                        Text(text = DateUtils.formatEpochDay(ui.dateEpochDay))
                        Text(
                            text = "완료율 ${ui.completionRatePercent}%",
                            style = MaterialTheme.typography.labelMedium,
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { datePickerOpen = true }) {
                        Icon(
                            imageVector = Icons.Filled.CalendarMonth,
                            contentDescription = "날짜 선택",
                        )
                    }
                    IconButton(onClick = { onOpenDate(dateEpochDay + 1) }) {
                        Icon(
                            imageVector = Icons.Filled.ChevronRight,
                            contentDescription = "다음 날짜",
                        )
                    }
                },
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { addDialogOpen = true }) {
                Icon(imageVector = Icons.Filled.Add, contentDescription = "추가")
            }
        },
    ) { innerPadding ->
        val pad = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = innerPadding.calculateTopPadding() + contentPadding.calculateTopPadding(),
            bottom = innerPadding.calculateBottomPadding() + contentPadding.calculateBottomPadding(),
        )
        Column(modifier = Modifier.fillMaxSize().padding(pad)) {
            if (ui.todos.isEmpty()) {
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "할 일이 없습니다.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(ui.todos, key = { it.id }) { item ->
                        TodoRow(
                            item = item,
                            onToggle = { vm.toggle(item) },
                            onEdit = { editTarget = item },
                            onDelete = { vm.delete(item) },
                        )
                    }
                }
            }
        }
    }

    if (datePickerOpen) {
        val initialMillis = DateUtils.epochDayToStartMillis(dateEpochDay)
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
        DatePickerDialog(
            onDismissRequest = { datePickerOpen = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val millis = pickerState.selectedDateMillis
                        if (millis != null) {
                            onOpenDate(DateUtils.epochDayFromMillis(millis))
                        }
                        datePickerOpen = false
                    },
                ) {
                    Text("확인")
                }
            },
            dismissButton = {
                TextButton(onClick = { datePickerOpen = false }) {
                    Text("취소")
                }
            },
        ) {
            DatePicker(state = pickerState)
        }
    }

    if (addDialogOpen) {
        AddEditTodoDialog(
            title = "할 일 추가",
            initialValue = "",
            onDismiss = { addDialogOpen = false },
            onConfirm = { text ->
                vm.add(text)
                addDialogOpen = false
            },
        )
    }

    val target = editTarget
    if (target != null) {
        AddEditTodoDialog(
            title = "할 일 수정",
            initialValue = target.title,
            onDismiss = { editTarget = null },
            onConfirm = { text ->
                vm.updateTitle(target, text)
                editTarget = null
            },
        )
    }
}

@Composable
private fun TodoRow(
    item: TodoItem,
    onToggle: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(checked = item.isDone, onCheckedChange = { onToggle() })
        Text(
            modifier = Modifier.weight(1f),
            text = item.title,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        IconButton(onClick = onEdit) {
            Icon(imageVector = Icons.Filled.Edit, contentDescription = "수정")
        }
        IconButton(onClick = onDelete) {
            Icon(imageVector = Icons.Filled.Delete, contentDescription = "삭제")
        }
    }
}

@Composable
private fun AddEditTodoDialog(
    title: String,
    initialValue: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    var text by remember(initialValue) { mutableStateOf(initialValue) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            TextField(
                value = text,
                onValueChange = { text = it },
                singleLine = true,
                placeholder = { Text("할 일을 입력하세요") },
            )
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(text) }) {
                Text("확인")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("취소")
            }
        },
    )
}
