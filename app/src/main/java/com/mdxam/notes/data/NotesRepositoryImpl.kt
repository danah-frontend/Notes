package com.mdxam.notes.data
import com.mdxam.notes.domain.ContentItem
import com.mdxam.notes.domain.Note
import com.mdxam.notes.domain.NotesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class NotesRepositoryImpl @Inject constructor(
    private val notesDao: NotesDao,
    private val imageFileManager: ImageFileManager
): NotesRepository {
    override suspend fun addNote(
        title: String,
        content: List<ContentItem>,
        isPinned: Boolean,
        updateAt: Long
    ) {
        val note = Note(0,title,content.processForStorage(),updateAt,isPinned)

        val noteDbModel = note.toDbModel()

        notesDao.addNote(noteDbModel)
    }

    override suspend fun deleteNote(noteId: Int) {

        val noteForDelete = notesDao.getNote(noteId = noteId).toEntity()

        notesDao.deleteNote(noteId)

        val urlsToDelete = noteForDelete.content.filterIsInstance<ContentItem.Image>().map{it.url}

        urlsToDelete.forEach {
            imageFileManager.deleteImage(it)
        }
    }

    override suspend fun editNote(note: Note) {
        val oldNote = notesDao.getNote(note.id).toEntity()

        val oldUrls = oldNote.content.filterIsInstance<ContentItem.Image>().map { it.url }

        val newUrls = note.content.filterIsInstance<ContentItem.Image>().map { it.url }

        val removeUrls = oldUrls - newUrls.toSet()

        removeUrls.forEach {
            imageFileManager.deleteImage(it)
        }

        val processContent = note.content.processForStorage()

        val processedNote = note.copy(content = processContent)

        notesDao.addNote(processedNote.toDbModel())
    }

    override fun getAllNotes(): Flow<List<Note>> {
        return notesDao.getAllNotes().map {noteList ->
            noteList.map {
                it.toEntity()
            }
        }
    }

    override suspend fun getNote(noteId: Int): Note {
        return notesDao.getNote(noteId).toEntity()
    }

    override fun searchNotes(query: String): Flow<List<Note>> {
        return notesDao.searchNotes(query).map {noteList ->
            noteList.map {
                it.toEntity()
            }
        }
    }

    override suspend fun switchPinnedStatus(noteId: Int) {
        notesDao.switchPinnedStatus(noteId)
    }

    private suspend fun List<ContentItem>.processForStorage(): List<ContentItem>{
        return map{contentItem ->
            when(contentItem){
                is ContentItem.Image -> {
                    if(imageFileManager.isInternal(contentItem.url)){
                        contentItem
                    }else{
                       val internalPath = imageFileManager.copyImageToInternalStorage(contentItem.url)
                        ContentItem.Image(internalPath)
                    }
                }
                is ContentItem.Text -> contentItem
            }
        }
    }
}