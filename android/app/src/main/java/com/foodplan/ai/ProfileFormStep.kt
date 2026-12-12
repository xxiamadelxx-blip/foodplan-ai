package com.foodplan.ai

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import com.foodplan.domain.WeeklyBudget
import com.foodplan.domain.FoodProfile
import com.foodplan.domain.CookingEffort
import com.foodplan.domain.KitchenEquipment
import com.foodplan.domain.FoodPortraitChoices
import com.foodplan.domain.FoodPreferences
import com.foodplan.domain.FoodPortrait
import com.foodplan.domain.StrictFoodRestrictions
import com.foodplan.domain.NutritionTargets
import com.foodplan.domain.CookingSkill
import com.foodplan.domain.MealRepetitionPreference
import com.foodplan.domain.NoveltyPreference
import com.foodplan.domain.OfflineRecipes
import com.foodplan.domain.ShoppingDisplayNames
import com.foodplan.domain.GroceryStoreChoices
import com.foodplan.domain.RecipeBatchStoragePolicy

@Composable
fun ProfileFormStep(step: Int, p: FoodProfile, change: (FoodProfile) -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        when (step) {
            0 -> {
                Section("О вас", "Эти данные нужны только для будущего расчёта рациона.")
                OneChoice("Пол", listOf("Женский","Мужской","Не указывать"), p.sex) {
                    change(p.copy(sex = it))
                }
                Field("Возраст, лет", p.age, true) { change(p.copy(age = it)) }
                Field("Рост, см", p.heightCm, true) { change(p.copy(heightCm = it)) }
                Field("Вес, кг", p.weightKg, true) { change(p.copy(weightKg = it)) }
                OneChoice("Активность", listOf("Низкая","Умеренная","Высокая","Очень высокая"),
                    p.activity) { change(p.copy(activity = it)) }
            }
            1 -> {
                Section("Цель питания", "Это выбор направления, не медицинское назначение.")
                OneChoice("Моя цель", listOf("Суперсушка","Похудение","Поддержание","Набор массы"),
                    p.goal) { change(p.copy(goal = it)) }
                Text("Режим «Суперсушка» не разрешает опасное ограничение калорий. Для несовершеннолетних изменение веса не рассчитывается автоматически.",
                    style = MaterialTheme.typography.bodyMedium)
            }
            2 -> {
                Section("Бюджет и магазины", "Рассчитываем рубли и полную стоимость упаковок.")
                Field("Город России", p.city) { change(p.copy(city = it)) }
                ExactBudgetSlider(p.budgetRub) { change(p.copy(budgetRub = it)) }
                MultiChoice("Где обычно покупаете?", GroceryStoreChoices.stores, p.stores) { store ->
                    val selected = p.stores.toggle(store)
                    change(p.copy(stores = selected,
                        maxStoreVisits = p.maxStoreVisits.coerceIn(1, selected.size.coerceAtLeast(1))))
                }
                Text("Выбор магазина пока не означает наличие интеграции с его ценами.",
                    style = MaterialTheme.typography.bodySmall)
            }
            3 -> {
                Section("Тип питания и строгие ограничения", "Аллергии, непереносимости и исключённые продукты всегда имеют приоритет над вкусом и бюджетом.")
                OneChoice("Тип питания", listOf("Всеядный", "Вегетарианский", "Веганский",
                    "Пескетарианский", "Халяль", "Кошерное", "Постное"), p.diet) { change(p.copy(diet = it)) }
                Text("Для халяльного, кошерного и постного питания требуется отдельная проверка состава и соответствия. До неё неподтверждённые блюда не рекомендуются.",
                    style = MaterialTheme.typography.bodySmall)
                Field("Аллергены (через запятую)", p.allergens) {
                    change(p.copy(allergens = it))
                }
                Field("Категорически исключить (через запятую)", p.disliked) {
                    change(p.copy(disliked = it))
                }
                val portrait = p.foodPortrait
                val restrictions = portrait.restrictions
                val preferences = portrait.preferences
                MultiChoice("Непереносимость (строгий фильтр)",
                    FoodPortraitChoices.intoleranceTerms, restrictions.intoleranceTerms) { term ->
                    change(p.copy(foodPortrait = portrait.copy(restrictions = restrictions.copy(
                        intoleranceTerms = restrictions.intoleranceTerms.toggle(term)))))
                }
                IngredientMultiChoice("Категорически исключить продукты",
                    restrictions.excludedIngredientIds, "portrait-excluded") { id ->
                    change(p.copy(foodPortrait = portrait.copy(restrictions = restrictions.copy(
                        excludedIngredientIds = restrictions.excludedIngredientIds.toggle(id)))))
                }
                Text("Непереносимость и категорические исключения нельзя отменить рекомендациями вкуса. При непроверенной маркировке продуктам с такими ограничениями рацион не формируется.",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall)
                IngredientMultiChoice("Любимые продукты (гибкое предпочтение)",
                    preferences.likedIngredientIds, "portrait-liked") { id ->
                    change(p.copy(foodPortrait = portrait.copy(preferences = preferences.copy(
                        likedIngredientIds = preferences.likedIngredientIds.toggle(id)))))
                }
                IngredientMultiChoice("Не люблю (понижает приоритет, но не запрещает)",
                    preferences.dislikedIngredientIds, "portrait-disliked") { id ->
                    change(p.copy(foodPortrait = portrait.copy(preferences = preferences.copy(
                        dislikedIngredientIds = preferences.dislikedIngredientIds.toggle(id)))))
                }
                MultiChoice("Любимые кухни", FoodPortraitChoices.cuisineTags,
                    preferences.cuisineTags) { tag ->
                    change(p.copy(foodPortrait = portrait.copy(preferences = preferences.copy(
                        cuisineTags = preferences.cuisineTags.toggle(tag)))))
                }
                MultiChoice("Вкусы, которые нравятся", FoodPortraitChoices.tasteTags,
                    preferences.tasteTags) { tag ->
                    change(p.copy(foodPortrait = portrait.copy(preferences = preferences.copy(
                        tasteTags = preferences.tasteTags.toggle(tag)))))
                }
                MultiChoice("Предпочитаемые способы приготовления",
                    FoodPortraitChoices.cookingMethodTags, preferences.cookingMethodTags) { tag ->
                    change(p.copy(foodPortrait = portrait.copy(preferences = preferences.copy(
                        cookingMethodTags = preferences.cookingMethodTags.toggle(tag)))))
                }
                CookingSkillChoice(preferences.skillLevel) { skill ->
                    change(p.copy(foodPortrait = portrait.copy(preferences = preferences.copy(
                        skillLevel = skill))))
                }
                PersonalNutritionTargets(portrait.nutritionTargets) { targets ->
                    change(p.copy(foodPortrait = portrait.copy(nutritionTargets = targets)))
                }
                Text("Аллергены являются строгим запретом. При неизвестном составе блюдо не будет признано безопасным.",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium)
            }
            4 -> {
                Section("Привычки и кухня", "Настроим порции и удобство готовки.")
                Field("На сколько человек", p.household, true) {
                    change(p.copy(household = it))
                }
                Field("Приёмов пищи в будни", p.mealsPerDay, true, "routine-weekdays") {
                    change(p.copy(mealsPerDay = it))
                }
                val routine = p.foodPortrait.routine
                Field("Приёмов пищи в выходные",
                    (routine.weekendMealsPerDay ?: p.mealsPerDay.toIntOrNull() ?: 3).toString(),
                    true, "routine-weekends") { value ->
                    val updated = routine.copy(weekendMealsPerDay = value.toIntOrNull())
                    change(p.copy(foodPortrait = p.foodPortrait.copy(routine = updated)))
                }
                OneChoice("Как вы относитесь к повторению блюд?",
                    MealRepetitionPreference.entries.map { it.title },
                    routine.repetitionPreference.title) { title ->
                    val selected = MealRepetitionPreference.entries.first { it.title == title }
                    change(p.copy(foodPortrait = p.foodPortrait.copy(
                        routine = routine.copy(repetitionPreference = selected))))
                }
                OneChoice("Как вы относитесь к новым блюдам?",
                    NoveltyPreference.entries.map { it.title },
                    routine.noveltyPreference.title) { title ->
                    val selected = NoveltyPreference.entries.first { it.title == title }
                    change(p.copy(foodPortrait = p.foodPortrait.copy(
                        routine = routine.copy(noveltyPreference = selected))))
                }
                Text("Отмечайте «Не пробовал» в опросе и подтверждайте приготовление: эти сигналы помогают выбирать новые или знакомые блюда. Это мягкое предпочтение и не меняет строгие ограничения.",
                    style = MaterialTheme.typography.bodySmall)
                val maxSafeBatchDays = RecipeBatchStoragePolicy.maxSafeBatchDays(p)
                val safeDefaultCookDays = routine.defaultCookAheadDays.coerceIn(1, maxSafeBatchDays)
                OneChoice("Готовить блюдо сразу на несколько дней",
                    (1..maxSafeBatchDays).map { "$it ${if (it == 1) "день" else "дня"}" },
                    "$safeDefaultCookDays ${if (safeDefaultCookDays == 1) "день" else "дня"}") {
                    val days = it.substringBefore(' ').toInt()
                    change(p.copy(foodPortrait = p.foodPortrait.copy(
                        routine = routine.copy(defaultCookAheadDays = days))))
                }
                Text("Неделя считается с понедельника: дни 1–5 — будни, дни 6–7 — выходные. Число блюд, повторы и готовность пробовать новое влияют на подбор; готовка на несколько дней задаёт исходный выбор при замене.",
                    style = MaterialTheme.typography.bodySmall)
                Field("Максимум минут на приготовление", p.cookingMinutes, true) {
                    change(p.copy(cookingMinutes = it))
                }
                CookingEffortChoice(p.cookingEffort) { level ->
                    change(p.copy(cookingEffort = level))
                }
                MultiChoice("Что есть на кухне?", KitchenEquipment.choices, p.appliances) {
                    change(p.copy(appliances = p.appliances.toggle(it)))
                }
                Text("Хранение продуктов", style = MaterialTheme.typography.titleMedium)
                fun changeStorageProfile(
                    refrigeratorAvailable: Boolean = p.refrigeratorAvailable,
                    freezerAvailable: Boolean = p.freezerAvailable
                ) {
                    val updated = p.copy(
                        refrigeratorAvailable = refrigeratorAvailable,
                        freezerAvailable = freezerAvailable
                    )
                    val maxSafeDays = RecipeBatchStoragePolicy.maxSafeBatchDays(updated)
                    change(updated.copy(foodPortrait = p.foodPortrait.copy(
                        routine = routine.copy(defaultCookAheadDays =
                            routine.defaultCookAheadDays.coerceIn(1, maxSafeDays))
                    )))
                }
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        modifier = Modifier.testTag("profile-storage-refrigerator"),
                        selected = p.refrigeratorAvailable,
                        onClick = { changeStorageProfile(
                            refrigeratorAvailable = !p.refrigeratorAvailable) },
                        label = { Text("Холодильник") }
                    )
                    FilterChip(
                        modifier = Modifier.testTag("profile-storage-freezer"),
                        selected = p.freezerAvailable,
                        onClick = { changeStorageProfile(
                            freezerAvailable = !p.freezerAvailable) },
                        label = { Text("Морозильник") }
                    )
                }
                Text("Для готовки на 2–4 дня нужен холодильник. Для 5–7 дней — " +
                    "ещё и морозильник; порции на поздние дни нужно заморозить.",
                    style = MaterialTheme.typography.bodySmall)
                Text("Число человек учитывается во всех порциях и продуктах. Бюджет и магазин выберете после знакомства, в разделе «Продукты».",
                    style = MaterialTheme.typography.bodyMedium)
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun IngredientMultiChoice(
    label: String,
    selectedIds: Set<String>,
    testTagPrefix: String,
    onToggle: (String) -> Unit
) {
    Text(label, style = MaterialTheme.typography.titleMedium)
    OfflineRecipes.ingredients.keys.sortedBy { ShoppingDisplayNames.forIngredient(it) }
        .chunked(2).forEach { pair ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                pair.forEach { id ->
                    FilterChip(
                        modifier = Modifier.weight(1f).testTag("$testTagPrefix-$id"),
                        selected = id in selectedIds,
                        onClick = { onToggle(id) },
                        label = { Text(ShoppingDisplayNames.forIngredient(id)) }
                    )
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }
}

@Composable
private fun CookingSkillChoice(selected: CookingSkill, onChoice: (CookingSkill) -> Unit) {
    val choices = listOf(
        "Не указывать" to CookingSkill.UNSPECIFIED,
        "Новичок" to CookingSkill.BEGINNER,
        "Уверенно готовлю" to CookingSkill.INTERMEDIATE,
        "Опытный" to CookingSkill.EXPERIENCED
    )
    Text("Мой кулинарный опыт", style = MaterialTheme.typography.titleMedium)
    choices.chunked(2).forEach { row ->
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            row.forEach { (label, skill) ->
                FilterChip(
                    modifier = Modifier.weight(1f).testTag("portrait-skill-${skill.name}"),
                    selected = selected == skill,
                    onClick = { onChoice(skill) },
                    label = { Text(label) }
                )
            }
            if (row.size == 1) Spacer(Modifier.weight(1f))
        }
    }
    Text("Уровень ограничивает сложность. Аллергии и ограничения проверяются раньше.",
        style = MaterialTheme.typography.bodySmall)
}

@Composable
private fun PersonalNutritionTargets(
    targets: NutritionTargets,
    onChange: (NutritionTargets) -> Unit
) {
    Text("Мои дневные ориентиры", style = MaterialTheme.typography.titleMedium)
    Text("Необязательные цели для мягкого подбора. Расчёты по составу продуктов предварительные.",
        style = MaterialTheme.typography.bodySmall)
    TargetField("Калории, ккал", targets.caloriesKcal, "calories") {
        onChange(targets.copy(caloriesKcal = it))
    }
    TargetField("Белки, г", targets.proteinGrams, "protein") {
        onChange(targets.copy(proteinGrams = it))
    }
    TargetField("Жиры, г", targets.fatGrams, "fat") {
        onChange(targets.copy(fatGrams = it))
    }
    TargetField("Углеводы, г", targets.carbsGrams, "carbs") {
        onChange(targets.copy(carbsGrams = it))
    }
}

@Composable
private fun TargetField(
    label: String,
    value: Int?,
    targetId: String,
    onChange: (Int?) -> Unit
) {
    val text = value?.toString().orEmpty()
    OutlinedTextField(
        value = text,
        onValueChange = { input ->
            if (input.length <= 5 && input.all { it in '0'..'9' })
                onChange(input.toIntOrNull())
        },
        label = { Text(label) },
        supportingText = { Text("Необязательно") },
        modifier = Modifier.fillMaxWidth().testTag("portrait-target-$targetId"),
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
    )
}

private fun Set<String>.toggle(value: String): Set<String> =
    if (value in this) this - value else this + value

@Composable
private fun Section(title: String, description: String) {
    Text(title, style = MaterialTheme.typography.titleLarge)
    Text(description, style = MaterialTheme.typography.bodyMedium)
}

@Composable
private fun Field(label: String, value: String, numeric: Boolean = false,
                  testTag: String? = null, onChange: (String) -> Unit) {
    val fieldModifier = if (testTag == null) Modifier.fillMaxWidth()
        else Modifier.fillMaxWidth().testTag(testTag)
    OutlinedTextField(
        value = value, onValueChange = onChange, label = { Text(label) },
        modifier = fieldModifier, singleLine = true,
        keyboardOptions = KeyboardOptions(
            keyboardType = if (numeric) KeyboardType.Decimal else KeyboardType.Text
        )
    )
}

/** Continuous gesture + exact numeric input, including 356 and 63 218 ₽. */
@Composable
private fun ExactBudgetSlider(value: String, onChange: (String) -> Unit) {
    val amount = WeeklyBudget.parse(value)
    Text("Бюджет на 7 дней", style = MaterialTheme.typography.titleMedium)
    Text("${amount ?: "—"} ₽", style = MaterialTheme.typography.headlineMedium)
    Slider(
        value = ((amount ?: WeeklyBudget.MIN_RUB).toFloat())
            .coerceIn(WeeklyBudget.MIN_RUB.toFloat(),WeeklyBudget.MAX_RUB.toFloat()),
        onValueChange = { onChange(it.roundToInt()
            .coerceIn(WeeklyBudget.MIN_RUB,WeeklyBudget.MAX_RUB).toString()) },
        valueRange = WeeklyBudget.MIN_RUB.toFloat()..WeeklyBudget.MAX_RUB.toFloat(),
        modifier = Modifier.fillMaxWidth().testTag("weekly-budget-slider")
    )
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text("100 ₽", style = MaterialTheme.typography.labelSmall)
        Text("100 000 ₽", style = MaterialTheme.typography.labelSmall)
    }
    OutlinedTextField(
        value = value,
        onValueChange = { entered ->
            if (WeeklyBudget.acceptsInput(entered))
                onChange(entered)
        },
        label = { Text("Точно до рубля: например 356 или 63 218") },
        modifier = Modifier.fillMaxWidth().testTag("weekly-budget-exact-input"), singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
        isError = value.isNotEmpty() && amount == null
    )
    Text(
        "Маленький бюджет не скрывает результат: неполная корзина будет показана с предупреждением о дефиците питания и непроверенных ценах.",
        style = MaterialTheme.typography.bodySmall
    )
}

@Composable
private fun OneChoice(label: String, options: List<String>, selection: String,
                      onChoice: (String) -> Unit) {
    Text(label, style = MaterialTheme.typography.titleMedium)
    options.chunked(2).forEach { pair ->
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            pair.forEach { item ->
                FilterChip(
                    modifier = Modifier.weight(1f),
                    selected = selection == item, onClick = { onChoice(item) },
                    label = { Text(item) }
                )
            }
            if (pair.size == 1) Spacer(Modifier.weight(1f))
        }
    }
}

@Composable
private fun MultiChoice(label: String, options: List<String>, chosen: Set<String>,
                        onToggle: (String) -> Unit) {
    Text(label, style = MaterialTheme.typography.titleMedium)
    options.chunked(2).forEach { pair ->
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            pair.forEach { item ->
                FilterChip(
                    modifier = Modifier.weight(1f),
                    selected = item in chosen, onClick = { onToggle(item) },
                    label = { Text(item) }
                )
            }
            if (pair.size == 1) Spacer(Modifier.weight(1f))
        }
    }
}

/** Full-width rows deliberately avoid truncating the third, long option. */
@Composable
private fun CookingEffortChoice(selected: CookingEffort, onChoice: (CookingEffort) -> Unit) {
    Text("Насколько хочешь заморочиться с рецептами?",
        style = MaterialTheme.typography.titleMedium)
    Text("Это сложность и количество грязной посуды. Лимит времени задаётся отдельно.",
        style = MaterialTheme.typography.bodySmall)
    CookingEffort.entries.forEach { level ->
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onChoice(level) }
                .padding(vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RadioButton(
                selected = selected == level,
                onClick = { onChoice(level) }
            )
            Spacer(Modifier.width(8.dp))
            Column(Modifier.weight(1f)) {
                Text(level.title, style = MaterialTheme.typography.bodyLarge)
                Text(level.description, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
