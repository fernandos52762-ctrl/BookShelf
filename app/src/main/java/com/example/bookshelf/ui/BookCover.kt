package com.example.bookshelf.ui

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.material3.MaterialTheme
import coil.compose.AsyncImage
import com.example.bookshelf.R

@Composable
fun BookCover(
    coverUrl: String?,
    title: String,
    modifier: Modifier = Modifier,
) {


    AsyncImage(
        model = coverUrl,
        contentDescription = "Cover of $title",
        contentScale = ContentScale.Crop,
        placeholder = painterResource(R.drawable.ic_book_placeholder),
        error = painterResource(R.drawable.ic_book_placeholder),
        fallback = painterResource(R.drawable.ic_book_placeholder),
        modifier = modifier
            .size(width = 64.dp, height = 96.dp)
            .clip(MaterialTheme.shapes.small)
    )
}
