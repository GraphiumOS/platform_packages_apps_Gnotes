/*
 *
 *  *  Copyright (c) 2026 Dhanush Sugganahalli <dhanush41230@gmail.com>
 *  *
 *  *  This program is free software; you can redistribute it and/or modify it under
 *  *  the terms of the GNU General Public License as published by the Free Software
 *  *  Foundation; either version 3 of the License, or (at your option) any later
 *  *  version.
 *  *
 *  *  This program is distributed in the hope that it will be useful, but WITHOUT ANY
 *  *  WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A
 *  *  PARTICULAR PURPOSE. See the GNU General Public License for more details.
 *  *
 *  *  You should have received a copy of the GNU General Public License along with
 *  *  this program.  If not, see <http://www.gnu.org/licenses/>.
 *
 */

package com.graphium.notes.di

import android.app.Application
import androidx.room.Room
import com.graphium.notes.notes.data.datasource.NoteDatabase
import com.graphium.notes.notes.data.repository.AndroidFileHandler
import com.graphium.notes.notes.data.repository.FileHandler
import com.graphium.notes.notes.data.repository.JsonHandler
import com.graphium.notes.notes.data.repository.KotlinxJsonHandler
import com.graphium.notes.notes.data.repository.NoteRepositoryImpl
import com.graphium.notes.notes.domain.repository.NoteRepository
import com.graphium.notes.notes.domain.usecase.AddNote
import com.graphium.notes.notes.domain.usecase.DeleteNote
import com.graphium.notes.notes.domain.usecase.ExportUseCases
import com.graphium.notes.notes.domain.usecase.GetNote
import com.graphium.notes.notes.domain.usecase.GetNotes
import com.graphium.notes.notes.domain.usecase.ImportUseCases
import com.graphium.notes.notes.domain.usecase.NoteUseCases
import com.graphium.notes.notes.domain.usecase.SearchNotesUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides
    @Singleton
    fun provideNoteDataBase(app: Application): NoteDatabase =
        Room
            .databaseBuilder(
                app,
                NoteDatabase::class.java,
                NoteDatabase.DATABASE_NAME,
            ).addMigrations(
                NoteDatabase.MIGRATION_2_3,
                NoteDatabase.MIGRATION_3_4,
                NoteDatabase.MIGRATION_4_5,
                NoteDatabase.MIGRATION_5_6,
            ).build()

    @Provides
    @Singleton
    fun provideNoteRepository(db: NoteDatabase): NoteRepository = NoteRepositoryImpl(db.noteDao)

    // NEW: Provides the FileHandler implementation
    @Provides
    @Singleton
    fun provideFileHandler(app: Application): FileHandler = AndroidFileHandler(app)

    // CORRECTED: Provides the concrete KotlinxJsonHandler implementation
    @Provides
    @Singleton
    fun provideJsonHandler(): JsonHandler = KotlinxJsonHandler()

    @Provides
    @Singleton
    fun provideNoteUseCaseId(
        repository: NoteRepository,
        jsonHandler: JsonHandler,
        fileHandler: FileHandler,
    ): NoteUseCases =
        NoteUseCases(
            deleteNote = DeleteNote(repository),
            addNote = AddNote(repository),
            getNote = GetNote(repository),
            getNotes = GetNotes(repository),
            searchNotes = SearchNotesUseCase(repository),
            importNotes = ImportUseCases(repository, fileHandler, jsonHandler),
            exportNotes = ExportUseCases(repository, fileHandler, jsonHandler),
        )
}
