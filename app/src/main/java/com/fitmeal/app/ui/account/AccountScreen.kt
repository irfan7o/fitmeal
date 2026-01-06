package com.fitmeal.app.ui.account

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fitmeal.app.R
import com.fitmeal.app.data.preferences.UserProfileDataStore
import com.fitmeal.app.data.repository.UserProfileRepository
import com.fitmeal.app.domain.model.HealthGoal
import com.fitmeal.app.domain.model.UserProfile

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountScreen() {
    val context = LocalContext.current
    val userProfileRepository = remember { UserProfileRepository(UserProfileDataStore(context)) }
    
    val viewModel: AccountViewModel = viewModel(
        factory = object : androidx.lifecycle.ViewModelProvider.Factory {
            override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                @Suppress("UNCHECKED_CAST")
                return AccountViewModel(userProfileRepository) as T
            }
        }
    )
    
    val userProfile by viewModel.userProfile.collectAsState()
    val saveState by viewModel.saveState.collectAsState()
    
    var editedProfile by remember { mutableStateOf(userProfile) }
    
    LaunchedEffect(userProfile) {
        editedProfile = userProfile
    }
    
    LaunchedEffect(saveState) {
        if (saveState is com.fitmeal.app.ui.account.SaveState.Saved) {
            kotlinx.coroutines.delay(2000)
            viewModel.resetSaveState()
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.account_title)) }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Goal Section
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = stringResource(R.string.profile_section),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Text(
                        text = stringResource(R.string.goal_label),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    
                    HealthGoal.values().forEach { goal ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = editedProfile.goal == goal,
                                onClick = { editedProfile = editedProfile.copy(goal = goal) }
                            )
                            Text(
                                text = goal.toDisplayString(),
                                modifier = Modifier.padding(start = 8.dp)
                            )
                        }
                    }
                }
            }
            
            // Dietary Preferences
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = stringResource(R.string.dietary_section),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    CheckboxRow(
                        label = stringResource(R.string.dietary_vegetarian),
                        checked = editedProfile.isVegetarian,
                        onCheckedChange = { editedProfile = editedProfile.copy(isVegetarian = it) }
                    )
                    
                    CheckboxRow(
                        label = stringResource(R.string.dietary_halal),
                        checked = editedProfile.isHalal,
                        onCheckedChange = { editedProfile = editedProfile.copy(isHalal = it) }
                    )
                    
                    CheckboxRow(
                        label = stringResource(R.string.dietary_lactose_intolerant),
                        checked = editedProfile.isLactoseIntolerant,
                        onCheckedChange = { editedProfile = editedProfile.copy(isLactoseIntolerant = it) }
                    )
                    
                    CheckboxRow(
                        label = stringResource(R.string.dietary_gluten_free),
                        checked = editedProfile.isGlutenFree,
                        onCheckedChange = { editedProfile = editedProfile.copy(isGlutenFree = it) }
                    )
                }
            }
            
            // Health Conditions
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = stringResource(R.string.conditions_section),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    CheckboxRow(
                        label = stringResource(R.string.condition_hypertension),
                        checked = editedProfile.hasHypertension,
                        onCheckedChange = { editedProfile = editedProfile.copy(hasHypertension = it) }
                    )
                    
                    CheckboxRow(
                        label = stringResource(R.string.condition_diabetes),
                        checked = editedProfile.hasDiabetes,
                        onCheckedChange = { editedProfile = editedProfile.copy(hasDiabetes = it) }
                    )
                    
                    CheckboxRow(
                        label = stringResource(R.string.condition_high_cholesterol),
                        checked = editedProfile.hasHighCholesterol,
                        onCheckedChange = { editedProfile = editedProfile.copy(hasHighCholesterol = it) }
                    )
                }
            }
            
            // Allergens
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = stringResource(R.string.allergens_section),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    CheckboxRow(
                        label = stringResource(R.string.allergen_milk),
                        checked = editedProfile.allergenMilk,
                        onCheckedChange = { editedProfile = editedProfile.copy(allergenMilk = it) }
                    )
                    
                    CheckboxRow(
                        label = stringResource(R.string.allergen_soy),
                        checked = editedProfile.allergenSoy,
                        onCheckedChange = { editedProfile = editedProfile.copy(allergenSoy = it) }
                    )
                    
                    CheckboxRow(
                        label = stringResource(R.string.allergen_nuts),
                        checked = editedProfile.allergenNuts,
                        onCheckedChange = { editedProfile = editedProfile.copy(allergenNuts = it) }
                    )
                    
                    CheckboxRow(
                        label = stringResource(R.string.allergen_gluten),
                        checked = editedProfile.allergenGluten,
                        onCheckedChange = { editedProfile = editedProfile.copy(allergenGluten = it) }
                    )
                }
            }
            
            // Save button
            Button(
                onClick = { viewModel.updateProfile(editedProfile) },
                modifier = Modifier.fillMaxWidth(),
                enabled = saveState !is com.fitmeal.app.ui.account.SaveState.Saving
            ) {
                when (saveState) {
                    is com.fitmeal.app.ui.account.SaveState.Saving -> CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    is com.fitmeal.app.ui.account.SaveState.Saved -> Text(stringResource(R.string.profile_saved))
                    else -> Text(stringResource(R.string.save_profile))
                }
            }
        }
    }
}

@Composable
private fun CheckboxRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
        Text(
            text = label,
            modifier = Modifier.padding(start = 8.dp)
        )
    }
}

@Composable
private fun HealthGoal.toDisplayString(): String {
    return when (this) {
        HealthGoal.LOSE_WEIGHT -> stringResource(R.string.goal_lose_weight)
        HealthGoal.MAINTAIN -> stringResource(R.string.goal_maintain)
        HealthGoal.GAIN_MUSCLE -> stringResource(R.string.goal_gain_muscle)
    }
}
