package com.mdxam.notes.presentation.screens.editing
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import coil3.compose.AsyncImage
import com.mdxam.notes.domain.ContentItem
import com.mdxam.notes.presentation.ui.theme.CustomIcons
import com.mdxam.notes.presentation.utils.DateFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditNoteScreen(
    modifier: Modifier = Modifier,
    noteId: Int,
    onFinished: () -> Unit,
    viewModel: EditNoteViewModel = hiltViewModel(
        creationCallback = {factory : EditNoteViewModel.Factory ->
            factory.create(noteId)
        }
    )
){
    val state = viewModel.state.collectAsState()

    val currentState = state.value

    var imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
        onResult = {uri ->
            uri?.let{
                viewModel.processCommand(EditNoteCommand.AddImage(uri))
            }
        }
    )

    when(currentState){
        is EditNoteState.Editing -> {
            Scaffold(modifier = modifier,
                topBar = {
                    TopAppBar(
                        title = {
                            Text(
                                text = "Edit Note",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = Color.Transparent,
                            navigationIconContentColor = MaterialTheme.colorScheme.onSurface
                        ),
                        navigationIcon = {Icon(
                            modifier = Modifier.padding(start = 16.dp, end = 8.dp)
                                .clickable {
                                    viewModel.processCommand(EditNoteCommand.Back)
                                },
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                        },
                        actions = {
                            Icon(
                                modifier = Modifier.padding(end = 16.dp)
                                    .clickable{
                                        viewModel.processCommand(EditNoteCommand.Delete)
                                    },
                                imageVector = Icons.Outlined.Delete,
                                contentDescription = "Back"
                            )
                            Icon(
                                modifier = Modifier.padding(end = 24.dp)
                                    .clickable {
                                        imagePicker.launch("image/*")
                                    },
                            imageVector = CustomIcons.ImagePlus,
                            contentDescription = "imagePlus",
                            tint = MaterialTheme.colorScheme.onSurface
                            )

                        }
                    )
                }
                ) {innerPadding ->
                    Column(modifier = Modifier.padding(innerPadding)) {
                        TextField(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                            value = currentState.note.title,
                            onValueChange = {
                                viewModel.processCommand(EditNoteCommand.InputTitle(it))
                            },
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent
                            ),
                            textStyle = TextStyle(
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            ),
                            placeholder = {
                                Text(
                                    text = "Title",
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f )
                                )
                            }
                        )
                        Text(
                            modifier = Modifier.padding(horizontal = 24.dp),
                            text = DateFormatter.formatDateToString(currentState.note.updatedAt),
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Content(
                            modifier = Modifier.weight(1f),
                            content = currentState.note.content,
                            onTextChange = { index, text ->
                                viewModel.processCommand(
                                    EditNoteCommand.InputContent(
                                        text,
                                        index
                                    )
                                )
                            },
                            onDeleteImageClick = {
                                viewModel.processCommand(EditNoteCommand.DeleteImage(it))
                            }
                        )
                        Button(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp),
                            onClick = {
                                viewModel.processCommand(EditNoteCommand.Save)
                            },
                            shape = RoundedCornerShape(10.dp),
                            enabled = currentState.isSaveEnabled,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                disabledContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                                contentColor = MaterialTheme.colorScheme.onPrimary,
                                disabledContentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            content = {
                                Text(
                                    text = "Save Note"
                                )
                            }
                        )
                    }

            }
        }
        EditNoteState.Finished -> onFinished()
        EditNoteState.Initial -> {}
    }
}

@Composable

private fun TextContent(
    modifier: Modifier = Modifier,
    text : String,
    onTextChange : (String) -> Unit
){
    TextField(
        modifier = modifier.fillMaxWidth().padding(horizontal = 8.dp),
        value = text,
        onValueChange = onTextChange,
        colors = TextFieldDefaults.colors(
            focusedContainerColor = Color.Transparent,
            unfocusedContainerColor = Color.Transparent,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent
        ),
        textStyle = TextStyle(
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        ),
        placeholder = {
            Text(
                text = text,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f )
            )
        }
    )
}

@Composable
private fun ImageContent(
    modifier: Modifier = Modifier,
    imageUrl : String,
    onDeleteImageClick : () -> Unit
){
    Box(
        modifier = modifier
    ){
        AsyncImage(
            modifier = Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(8.dp)),
            model = imageUrl,
            contentDescription = "image",
            contentScale = ContentScale.FillWidth
        )
        Icon(
            modifier = Modifier.align(Alignment.TopEnd)
                .padding(8.dp)
                .size(24.dp)
                .clickable{
                    onDeleteImageClick()
                },
            imageVector = Icons.Default.Close,
            contentDescription = "Delete image",
            tint = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun ImageGroup(
    modifier: Modifier = Modifier,
    imageUrls : List<String>,
    onDeleteImageClick: (Int) -> Unit
){
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        imageUrls.forEachIndexed { index, url ->
            ImageContent(
                modifier = Modifier.weight(1f),
                imageUrl = url,
                onDeleteImageClick = { onDeleteImageClick(index) }
            )
        }
    }
}

@Composable
private fun Content(
    modifier: Modifier = Modifier,
    content : List<ContentItem>,
    onDeleteImageClick : (Int) -> Unit,
    onTextChange : (Int, String) -> Unit
){
    LazyColumn(
        modifier = modifier
    ) {
        content.forEachIndexed { index, item ->
            item(key = index){
                when(item){
                    is ContentItem.Image -> {
                        val isAlreadyDisplay = index > 0 && content[index-1] is ContentItem.Image
                        content
                            .takeIf { !isAlreadyDisplay }
                            ?.drop(index)
                            ?.takeWhile {
                                it is ContentItem.Image
                            }?.map {(it as ContentItem.Image).url }
                            ?.let {
                                ImageGroup(
                                    modifier = Modifier.padding(horizontal = 24.dp),
                                    imageUrls = it,
                                    onDeleteImageClick = { imageIndex ->
                                        onDeleteImageClick(index + imageIndex)
                                    })
                            }
                    }
                    is ContentItem.Text -> {
                        TextContent(
                            text = item.content,
                            onTextChange = {
                                onTextChange(index, it)
                            }
                        )
                    }
                }
            }
        }
    }
}