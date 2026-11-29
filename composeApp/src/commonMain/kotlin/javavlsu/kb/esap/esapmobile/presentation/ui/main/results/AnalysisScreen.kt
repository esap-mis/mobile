package javavlsu.kb.esap.esapmobile.presentation.ui.main.results

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBackIos
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import esapmobile.composeapp.generated.resources.*
import javavlsu.kb.esap.esapmobile.core.data.MainViewModel
import javavlsu.kb.esap.esapmobile.core.domain.api.ApiResponse
import javavlsu.kb.esap.esapmobile.core.domain.model.response.AnalysisResponse
import javavlsu.kb.esap.esapmobile.core.domain.model.response.MedicalCardResponse
import javavlsu.kb.esap.esapmobile.presentation.component.CircularProgress
import javavlsu.kb.esap.esapmobile.presentation.component.DocumentCard
import javavlsu.kb.esap.esapmobile.presentation.component.ResponseDialog
import javavlsu.kb.esap.esapmobile.presentation.theme.*
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import kotlinx.datetime.LocalDateTime

@Composable
fun AnalysisScreen(
    patientId: Long,
    mainViewModel: MainViewModel = koinViewModel(),
    onBackPressed: () -> Unit
) {
    var responseMessage by remember { mutableStateOf("") }
    var showDialog by remember { mutableStateOf(false) }
    val medicalCardResponse by mainViewModel.medicalCardState.collectAsState()

    LaunchedEffect(Unit) {
        patientId.let { patientId ->
            mainViewModel.getPatientMedicalCard(patientId)
        }
    }

    if (medicalCardResponse is ApiResponse.Loading) {
        CircularProgress()
    } else {
        Column(
            modifier = Modifier
                .padding(10.dp)
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (medicalCardResponse is ApiResponse.Success) {
                val medicalCard = (medicalCardResponse as ApiResponse.Success).data

                Row(
                    modifier = Modifier
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.Start,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBackPressed,
                        modifier = Modifier.padding(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowBackIos,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    Text(
                        text = stringResource(Res.string.analysis),
                        fontSize = 22.sp,
                        fontWeight = FontWeight.W600,
                        color = MaterialTheme.colorScheme.onBackground,
                        textAlign = TextAlign.Center
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                AnalysisList(medicalCard = medicalCard)
            }
        }
    }

    if (showDialog) {
        ResponseDialog(responseMessage) {
            showDialog = false
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalysisList(
    medicalCard: MedicalCardResponse
) {
    val searchText = remember { mutableStateOf("") }
    val filteredMedicalRecords = medicalCard.medicalRecord.filter { medicalRecord ->
        medicalRecord.analyzes.any { analysis ->
            analysis.name.contains(searchText.value, ignoreCase = true) ||
                    analysis.date.contains(searchText.value, ignoreCase = true)
        }
    }

    Column {
        SearchBar(
            query = searchText.value,
            onQueryChange = { text ->
                searchText.value = text
            },
            onSearch = {},
            active = false,
            onActiveChange = {},
            placeholder = { Text(text = stringResource(Res.string.search_analysis)) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            leadingIcon = {
                Icon(
                    imageVector = Icons.Outlined.Search,
                    contentDescription = null,
                    modifier = Modifier
                        .size(18.dp)
                        .clickable {}
                )
            }
        ) {}

        if (filteredMedicalRecords.isNotEmpty()) {
            LazyColumn {
                items(filteredMedicalRecords) { medicalRecord ->
                    DisplayAnalysis(medicalRecord.analyzes)
                }
            }
        } else {
            Text(text = stringResource(Res.string.no_analysis), modifier = Modifier.padding(16.dp))
        }
    }
}

@Composable
fun DisplayAnalysis(analysis: List<AnalysisResponse>) {
    Column {
        analysis.forEach { analysisItem ->
            AnalysisCard(analysisItem)
        }
    }
}

@Composable
fun AnalysisCard(analysis: AnalysisResponse) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .padding(8.dp)
                    .fillMaxWidth()
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .height(35.dp)
                        .wrapContentWidth()
                        .defaultMinSize(minWidth = 120.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            if (analysis.result == stringResource(Res.string.analysis_ready))
                                MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.errorContainer
                        )
                ) {
                    Text(
                        text = analysis.result,
                        color = if (analysis.result == stringResource(Res.string.analysis_ready))
                            MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onErrorContainer,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.W500,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .height(35.dp)
                        .wrapContentWidth()
                        .defaultMinSize(minWidth = 120.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    val parsedDate = LocalDateTime.parse(analysis.date)
                    Text(
                        text = "${parsedDate.dayOfMonth.toString().padStart(2, '0')}.${parsedDate.monthNumber.toString().padStart(2, '0')}.${parsedDate.year} в ${parsedDate.hour.toString().padStart(2, '0')}:${parsedDate.minute.toString().padStart(2, '0')}",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.W500,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }
            Row(Modifier.padding(8.dp)) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = analysis.name,
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Spacer(modifier = Modifier.height(18.dp))
            DocumentCard(
                title = stringResource(Res.string.analysis_results),
                fileName = "test-analysis",
                downloadUrl = "https://clck.ru/3AdYbg"
            )
        }
    }
}