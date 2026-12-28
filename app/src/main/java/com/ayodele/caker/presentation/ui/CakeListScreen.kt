package com.ayodele.caker.presentation.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.ayodele.caker.R
import com.ayodele.caker.domain.Cake

@Composable
fun CakeListScreen(
    state: CakeState,
    onIntent: (CakeIntent) -> Unit,
) {
    CakeListContent(
        state = state,
        onIntent = onIntent
    )
    state.selectedCake?.let {
        CakeDetailsDialog(
            cake = it,
            onDismissRequest = { onIntent(CakeIntent.DismissDialog) },
        )
    }
}

@Composable
fun CakeListContent(
    state: CakeState,
    onIntent: (CakeIntent) -> Unit,
) {
    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        PullToRefreshBox(
            isRefreshing = state.isLoading,
            onRefresh = { onIntent(CakeIntent.Load) },
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column {
                Text(
                    text = stringResource(R.string.app_name),
                    modifier = Modifier.padding(8.dp),
                    style = MaterialTheme.typography.headlineLargeEmphasized.copy(
                        fontWeight = FontWeight.Bold
                    )
                )

                when {
                    state.cakes.isNotEmpty() -> {
                        CakeList(
                            cakes = state.cakes,
                            onItemClick = { onIntent(CakeIntent.CakeClicked(it)) }
                        )
                    }
                    !state.isLoading || state.loadFailed -> {
                        RetryMessage(
                            message = stringResource(id = if (state.loadFailed) R.string.cake_load_error else R.string.no_cakes),
                            retry = { onIntent(CakeIntent.Load) },
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CakeList(
    modifier: Modifier = Modifier,
    cakes: List<Cake>,
    onItemClick: (Cake) -> Unit
) {
    val rowDuration = 520
    val stagger = 110
    val lastStagger = 5
    val elapsed = remember { Animatable(0f) }
    LaunchedEffect(cakes.isNotEmpty()) {
        if (cakes.isNotEmpty()) {
            val duration = rowDuration + lastStagger * stagger
            elapsed.snapTo(0f)
            elapsed.animateTo(duration.toFloat(), tween(duration, easing = LinearEasing))
        }
    }

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        itemsIndexed(cakes, key = { _, cake -> cake.title }) { index, cake ->
            CakeItem(
                cake = cake,
                onClick = { onItemClick(cake) },
                modifier = Modifier
                    .animateItem(
                        fadeInSpec = tween(durationMillis = 300),
                        fadeOutSpec = tween(durationMillis = 200),
                        placementSpec = spring(stiffness = Spring.StiffnessMediumLow)
                    )
                    .graphicsLayer {
                        val delay = index.coerceAtMost(lastStagger) * stagger
                        val fraction = ((elapsed.value - delay) / rowDuration).coerceIn(0f, 1f)
                        val progress = FastOutSlowInEasing.transform(fraction)
                        alpha = progress
                        translationY = 56.dp.toPx() * (1f - progress)
                    }
            )
        }
    }
}

@Composable
private fun CakeItem(
    modifier: Modifier = Modifier,
    cake: Cake,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier.fillMaxWidth().clickable { onClick() },
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop,
                model = cake.image,
                error = painterResource(R.drawable.ic_cake_placeholder),
                contentDescription = null
            )
            Text(
                text = cake.title,
                fontSize = 16.sp
            )
        }
        HorizontalDivider(
            thickness = (0.8).dp,
            color = Color.LightGray
        )
    }

}

@Composable
private fun RetryMessage(
    modifier: Modifier = Modifier,
    message: String,
    retry: () -> Unit
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ){
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = message,
                fontSize = 16.sp
            )
            Button(
                onClick = retry,
            ){
                Text(text = stringResource(R.string.retry))
            }
        }
    }
}
