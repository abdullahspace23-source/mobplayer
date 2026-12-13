package dev.anilbeesetti.nextplayer.feature.videopicker.composables

import android.content.Context
import android.content.Intent
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.Settings
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import dev.anilbeesetti.nextplayer.core.common.extensions.getPath
import dev.anilbeesetti.nextplayer.core.media.services.TransferEvent
import dev.anilbeesetti.nextplayer.core.media.services.TransferMode
import dev.anilbeesetti.nextplayer.core.media.services.TransferProgress
import dev.anilbeesetti.nextplayer.core.media.services.TransferResult
import dev.anilbeesetti.nextplayer.core.ui.R
import dev.anilbeesetti.nextplayer.core.ui.designsystem.NextIcons
import java.io.File
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext

object MobFolderPicker {
    class Request(val mode: TransferMode, val count: Int) {
        val result = CompletableDeferred<String?>()
    }

    var request by mutableStateOf<Request?>(null)
        private set

    suspend fun pick(mode: TransferMode, count: Int): String? {
        val current = Request(mode, count)
        request = current
        return try {
            current.result.await()
        } finally {
            if (request === current) request = null
        }
    }
}

private fun File.subFolders(): List<File> = listFiles().orEmpty()
    .filter { it.isDirectory && !it.name.startsWith(".") }
    .sortedBy { it.name.lowercase() }

@Composable
fun MobFolderPickerHost() {
    val request = MobFolderPicker.request ?: return
    val context = LocalContext.current
    val root = Environment.getExternalStorageDirectory()
    var path by remember(request) { mutableStateOf(root.path) }
    var refresh by remember { mutableIntStateOf(0) }
    var newName by remember(request) { mutableStateOf<String?>(null) }
    val folders by produceState(emptyList<Pair<File, Int>>(), path, refresh) {
        value = withContext(Dispatchers.IO) { File(path).subFolders().map { it to it.subFolders().size } }
    }
    val verb = if (request.mode == TransferMode.MOVE) "Move" else "Copy"

    fun goUp() {
        if (path == root.path) {
            request.result.complete(null)
        } else {
            path = File(path).parent ?: root.path
        }
    }

    Dialog(onDismissRequest = { goUp() }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(modifier = Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { goUp() }) { Icon(NextIcons.ArrowBack, contentDescription = "Back") }
                    Text(verb, style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f).padding(start = 8.dp))
                    IconButton(onClick = { request.result.complete(null) }) { Icon(NextIcons.Close, contentDescription = "Close") }
                }
                                Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("Phone Storage" + path.removePrefix(root.path), color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f))
                    Text("${request.count} item selected", modifier = Modifier.padding(start = 12.dp))
                }
                if (Build.VERSION.SDK_INT >= 30 && !Environment.isExternalStorageManager()) {
                    TextButton(onClick = {
                        context.startActivity(
                            Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION, Uri.parse("package:" + context.packageName)),
                        )
                    }) { Text("Allow All files access") }
                }
                                Box(modifier = Modifier.weight(1f)) { LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 96.dp)) {
                    items(folders, key = { it.first.path }) { (folder, count) ->
                        Row(
                            modifier = Modifier.fillMaxWidth().clickable { path = folder.path }.padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = ImageVector.vectorResource(R.drawable.folder_thumb),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier.width(72.dp).aspectRatio(20 / 17f),
                            )
                            Column(modifier = Modifier.padding(start = 20.dp)) {
                                Text(folder.name, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = if (count == 1) "1 folder" else "$count folders",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
                                Row(modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Button(onClick = { newName = "" }) { Text("+ New folder") }
                    Spacer(modifier = Modifier.weight(1f))
                    Button(onClick = { request.result.complete(path) }) { Text("$verb here") }
                } }
            }
        }
    }

    newName?.let { name ->
        AlertDialog(
            onDismissRequest = { newName = null },
            title = { Text("New folder") },
            text = { OutlinedTextField(value = name, onValueChange = { newName = it }, singleLine = true) },
            confirmButton = {
                TextButton(onClick = {
                    val folder = File(path, name.trim())
                    if (name.isNotBlank() && '/' !in name && folder.mkdir()) {
                        path = folder.path
                        refresh++
                    } else {
                        Toast.makeText(context, "Could not create folder", Toast.LENGTH_SHORT).show()
                    }
                    newName = null
                }) { Text("Create") }
            },
            dismissButton = { TextButton(onClick = { newName = null }) { Text("Cancel") } },
        )
    }
}

fun transferToFolder(context: Context, uris: List<Uri>, folder: File, mode: TransferMode): Flow<TransferEvent> = flow {
    val found = uris.map { uri -> context.getPath(uri = uri)?.let { File(it) } }
    val (same, files) = found.partition { mode == TransferMode.MOVE && it?.parentFile?.path == folder.path }
    val total = files.sumOf { it?.length() ?: 0L }
    var done = 0L
    var succeeded = 0
    var notDeleted = false

    files.forEachIndexed { index, source ->
        val size = source?.length() ?: 0L

        fun progress(copied: Long) = TransferEvent.Progress(
            progress = TransferProgress(
                totalFiles = files.size,
                currentIndex = index,
                currentName = source?.name,
                currentBytesCopied = copied,
                currentBytesTotal = size,
                overallBytesCopied = done + copied,
                overallBytesTotal = total,
            ),
        )

        emit(progress(0L))
        if (source == null || !source.isFile) return@forEachIndexed
        var unfinished: File? = null
        try {
            val extension = if (source.extension.isEmpty()) "" else ".${source.extension}"
            var target = File(folder, source.name)
            var number = 1
            while (!target.createNewFile()) {
                target = File(folder, "${source.nameWithoutExtension} (${number++})$extension")
            }
            unfinished = target
            if (!(mode == TransferMode.MOVE && source.renameTo(target))) {
                source.inputStream().use { input ->
                    target.outputStream().use { output ->
                        val buffer = ByteArray(1024 * 1024)
                        var copied = 0L
                        while (true) {
                            currentCoroutineContext().ensureActive()
                            val read = input.read(buffer)
                            if (read < 0) break
                            output.write(buffer, 0, read)
                            copied += read
                            emit(progress(copied))
                        }
                        output.fd.sync()
                    }
                }
                check(target.length() == size)
                if (mode == TransferMode.MOVE && !source.delete()) notDeleted = true
            }
            unfinished = null
            succeeded++
            MediaScannerConnection.scanFile(context, arrayOf(source.path, target.path), null, null)
        } catch (e: CancellationException) {
            unfinished?.delete()
            throw e
        } catch (e: Exception) {
            unfinished?.delete()
        }
        done += size
    }

    emit(
        TransferEvent.Completed(
            result = TransferResult(
                succeeded = succeeded,
                failed = files.size - succeeded,
                sameFolderSkipped = same.size,
                originalsNotDeleted = notDeleted,
            ),
        ),
    )
}.flowOn(Dispatchers.IO)
