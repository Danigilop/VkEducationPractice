package com.obpiub.vkeducationpractice.presentation

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.obpiub.vkeducationpractice.R
import com.obpiub.vkeducationpractice.domain.App
import com.obpiub.vkeducationpractice.domain.CatalogApp
import com.obpiub.vkeducationpractice.domain.Category

@Composable
fun AppDetailsContent(
    app: App,
    showcasePages: List<List<CatalogApp>>,
    modifier: Modifier = Modifier,
    onBackClick:() ->Unit,
    onAppClick:(String) -> Unit,
    onShareClick:() -> Unit,
    onInstallClick:() -> Unit,
    onWishlistClick: () -> Unit,
    installState: InstallState,
) {
    val context = LocalContext.current
    val underDevelopmentText = stringResource(R.string.under_developement)

    var descriptionCollapsed by rememberSaveable(app.id) { mutableStateOf(false) }

    Column(modifier = modifier
        .verticalScroll(rememberScrollState())) {
        Toolbar(
            onBackClick = onBackClick,
            onShareClick = onShareClick,
            isInWishlist = app.isInWishlist,
            onWishlistClick = onWishlistClick,
        )
        Spacer(Modifier.height(8.dp))
        AppDetailsHeader(
            app = app,
            modifier = Modifier.padding(horizontal = 16.dp),
        )
        Spacer(Modifier.height(16.dp))
        InstallButton(
            installState = installState,
            onClick =onInstallClick,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        )
        Spacer(Modifier.height(12.dp))
        ScreenshotsList(
            screenshotUrlList = app.screenshotUrlList,
            contentPadding = PaddingValues(horizontal = 16.dp),
        )
        Spacer(Modifier.height(12.dp))
        AppDescription(
            description = app.description,
            collapsed = descriptionCollapsed,
            onReadMoreClick = {
                descriptionCollapsed = true
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
        )
        Spacer(Modifier.height(12.dp))
        HorizontalDivider(
            modifier = Modifier.padding(horizontal = 16.dp),
            color = MaterialTheme.colorScheme.outlineVariant,
        )
        Spacer(Modifier.height(12.dp))
        Developer(
            name = app.developer,
            onClick = {
                Toast.makeText(context, underDevelopmentText, Toast.LENGTH_SHORT).show()
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp),
        )
        Spacer(Modifier.height(12.dp))
        AppShowcase(
            showcasePages,
            modifier = Modifier
                .padding(start = 16.dp),
            onAppClick = onAppClick,
        )
    }
}

@Composable
fun AppDetailsScreen(
    state: AppDetailsState,
    modifier: Modifier = Modifier,
    onBackClick: () -> Unit,
    onAppClick: (String) -> Unit,
    onShareClick: () -> Unit,
    onInstallClick: () -> Unit,
    onWishlistClick: () -> Unit,
) {
    when (state) {
        is AppDetailsState.Content -> {
            AppDetailsContent(
                app = state.app,
                showcasePages = state.showcasePages,
                modifier = modifier,
                onBackClick = onBackClick,
                onAppClick = onAppClick,
                onShareClick = onShareClick,
                onInstallClick = onInstallClick,
                onWishlistClick = onWishlistClick,
                installState = state.installState,

            )
        }

        is AppDetailsState.NotFound -> {

            Column(modifier = modifier) {
                Text("Приложение не найдено")
                TextButton(onClick = onBackClick) {
                    Text("Назад")
                }
            }
        }

        is AppDetailsState.Error ->{
            Column(modifier = modifier) {
                Text(state.message)
                TextButton(onBackClick) {
                    Text("назад")
                }
            }
        }
        is AppDetailsState.Loading -> {
            CircularProgressIndicator()
        }
    }
}