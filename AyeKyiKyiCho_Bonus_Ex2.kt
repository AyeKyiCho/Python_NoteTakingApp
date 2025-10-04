import javax.swing.*
import java.awt.*
import java.io.File
import java.io.FileWriter
import java.io.FileReader
import java.io.BufferedReader
import java.io.IOException

// --- Common Data Model ---
data class Note(val title: String, val content: String)

class NoteModel {
    private val notes = mutableListOf<Note>()

    fun getNotes(): List<Note> {
        return notes
    }

    fun addNote(title: String, content: String) {
        if (title.isNotEmpty() && content.isNotEmpty()) {
            notes.add(Note(title, content))
        }
    }

    fun deleteNote(note: Note) {
        notes.remove(note)
    }

    fun deleteNotes(notesToDelete: List<Note>) {
        notes.removeAll(notesToDelete)
    }

    // Load notes from a file
    fun loadNotesFromFile(file: File) {
        if (file.exists()) {
            try {
                val bufferedReader = BufferedReader(FileReader(file))
                var line: String?
                while (bufferedReader.readLine().also { line = it } != null) {
                    val parts = line!!.split(" | ")
                    if (parts.size == 2) {
                        notes.add(Note(parts[0], parts[1]))
                    }
                }
                bufferedReader.close()
            } catch (e: IOException) {
                e.printStackTrace()
            }
        }
    }

    // Save notes to a file
    fun saveNotesToFile(file: File) {
        try {
            val writer = FileWriter(file)
            notes.forEach { note ->
                writer.write("${note.title} | ${note.content}\n")
            }
            writer.close()
        } catch (e: IOException) {
            e.printStackTrace()
        }
    }
}

// --- MVC Implementation (Model-View-Controller) ---
class NoteViewMVC {
    val frame = JPanel(BorderLayout())
    val titleLabel = JLabel("Note Title: ")
    val contentLabel = JLabel("Note Content: ")
    val titleTextField = JTextField(15)
    val contentTextField = JTextField(20)
    val addButton = JButton("Add Note")
    val deleteButton = JButton("Delete Notes")
    val searchButton = JButton("Search Notes")
    val searchTextField = JTextField(15)
    val noteListModel = DefaultListModel<String>()
    val noteList = JList(noteListModel)
    val titleDisplay = JLabel("MVC - Note Taking App", JLabel.CENTER)

    init {
        val panel = JPanel()
        panel.layout = FlowLayout()
        panel.add(titleLabel)
        panel.add(titleTextField)
        panel.add(contentLabel)
        panel.add(contentTextField)
        panel.add(addButton)
        panel.add(deleteButton)
        panel.add(searchTextField)
        panel.add(searchButton)

        noteList.selectionMode = ListSelectionModel.MULTIPLE_INTERVAL_SELECTION
        noteList.visibleRowCount = 5

        frame.add(titleDisplay, BorderLayout.NORTH)
        frame.add(panel, BorderLayout.CENTER)
        frame.add(JScrollPane(noteList), BorderLayout.SOUTH)

        // Set background color for MVC
        frame.background = Color.LIGHT_GRAY
    }

    fun getNoteTitle(): String {
        return titleTextField.text
    }

    fun getNoteContent(): String {
        return contentTextField.text
    }

    fun getSearchText(): String {
        return searchTextField.text
    }

    fun setNotesDisplay(notes: List<Note>) {
        noteListModel.clear()
        notes.forEach { note ->
            noteListModel.addElement("Title: ${note.title} - Content: ${note.content}")
        }
    }

    fun addAddButtonListener(listener: (String, String) -> Unit) {
        addButton.addActionListener { listener(getNoteTitle(), getNoteContent()) }
    }

    fun addDeleteButtonListener(listener: (List<Note>) -> Unit) {
        deleteButton.addActionListener {
            val selectedIndices = noteList.selectedIndices
            if (selectedIndices.isNotEmpty()) {
                val selectedNotes = selectedIndices.map { index ->
                    val selectedNote = noteListModel.getElementAt(index)
                    val noteTitle = selectedNote.substringAfter("Title: ").substringBefore(" -")
                    val noteContent = selectedNote.substringAfter("Content: ")
                    Note(noteTitle, noteContent)
                }
                listener(selectedNotes)
            } else {
                JOptionPane.showMessageDialog(frame, "Please select one or more notes to delete.", "No Notes Selected", JOptionPane.WARNING_MESSAGE)
            }
        }
    }

    fun addSearchButtonListener(listener: (String) -> Unit) {
        searchButton.addActionListener { listener(getSearchText()) }
    }
}

// --- MVP Implementation (Model-View-Presenter) ---
interface NoteViewMVP {
    fun showNotes(notes: List<Note>)
    fun setAddButtonListener(listener: (String, String) -> Unit)
    fun setDeleteButtonListener(listener: (List<Note>) -> Unit)
    fun setSearchButtonListener(listener: (String) -> Unit)
}

class NoteViewMVPImpl : NoteViewMVP {
    val frame = JPanel(BorderLayout())
    val titleLabel = JLabel("Note Title: ")
    val contentLabel = JLabel("Note Content: ")
    val titleTextField = JTextField(15)
    val contentTextField = JTextField(20)
    val addButton = JButton("Add Note")
    val deleteButton = JButton("Delete Notes")
    val searchButton = JButton("Search Notes")
    val searchTextField = JTextField(15)
    val noteListModel = DefaultListModel<String>()
    val noteList = JList(noteListModel)
    val titleDisplay = JLabel("MVP - Note Taking App", JLabel.CENTER)

    init {
        val panel = JPanel()
        panel.layout = FlowLayout()
        panel.add(titleLabel)
        panel.add(titleTextField)
        panel.add(contentLabel)
        panel.add(contentTextField)
        panel.add(addButton)
        panel.add(deleteButton)
        panel.add(searchTextField)
        panel.add(searchButton)

        noteList.selectionMode = ListSelectionModel.MULTIPLE_INTERVAL_SELECTION
        noteList.visibleRowCount = 5

        frame.add(titleDisplay, BorderLayout.NORTH)
        frame.add(panel, BorderLayout.CENTER)
        frame.add(JScrollPane(noteList), BorderLayout.SOUTH)

        // Set background color for MVP
        frame.background = Color.CYAN
    }

    override fun showNotes(notes: List<Note>) {
        noteListModel.clear()
        notes.forEach { note ->
            noteListModel.addElement("Title: ${note.title} - Content: ${note.content}")
        }
    }

    override fun setAddButtonListener(listener: (String, String) -> Unit) {
        addButton.addActionListener { listener(titleTextField.text, contentTextField.text) }
    }

    override fun setDeleteButtonListener(listener: (List<Note>) -> Unit) {
        deleteButton.addActionListener {
            val selectedIndices = noteList.selectedIndices
            if (selectedIndices.isNotEmpty()) {
                val selectedNotes = selectedIndices.map { index ->
                    val selectedNote = noteListModel.getElementAt(index)
                    val noteTitle = selectedNote.substringAfter("Title: ").substringBefore(" -")
                    val noteContent = selectedNote.substringAfter("Content: ")
                    Note(noteTitle, noteContent)
                }
                listener(selectedNotes)
            } else {
                JOptionPane.showMessageDialog(frame, "Please select one or more notes to delete.", "No Notes Selected", JOptionPane.WARNING_MESSAGE)
            }
        }
    }

    override fun setSearchButtonListener(listener: (String) -> Unit) {
        searchButton.addActionListener { listener(searchTextField.text) }
    }
}

// --- MVVM Implementation (Model-View-ViewModel) ---
class NoteViewModel(private val model: NoteModel) {
    val notes: List<Note>
        get() = model.getNotes()

    fun addNote(title: String, content: String) {
        model.addNote(title, content)
    }

    fun deleteNotes(notesToDelete: List<Note>) {
        model.deleteNotes(notesToDelete)
    }

    fun searchNotes(query: String): List<Note> {
        return model.getNotes().filter {
            it.title.contains(query, ignoreCase = true) || it.content.contains(query, ignoreCase = true)
        }
    }
}

class NoteViewMVVM {
    val frame = JPanel(BorderLayout())
    val titleLabel = JLabel("Note Title: ")
    val contentLabel = JLabel("Note Content: ")
    val titleTextField = JTextField(15)
    val contentTextField = JTextField(20)
    val addButton = JButton("Add Note")
    val deleteButton = JButton("Delete Notes")
    val searchButton = JButton("Search Notes")
    val searchTextField = JTextField(15)
    val noteListModel = DefaultListModel<String>()
    val noteList = JList(noteListModel)
    val titleDisplay = JLabel("MVVM - Note Taking App", JLabel.CENTER)

    init {
        val panel = JPanel()
        panel.layout = FlowLayout()
        panel.add(titleLabel)
        panel.add(titleTextField)
        panel.add(contentLabel)
        panel.add(contentTextField)
        panel.add(addButton)
        panel.add(deleteButton)
        panel.add(searchTextField)
        panel.add(searchButton)

        noteList.selectionMode = ListSelectionModel.MULTIPLE_INTERVAL_SELECTION
        noteList.visibleRowCount = 5

        frame.add(titleDisplay, BorderLayout.NORTH)
        frame.add(panel, BorderLayout.CENTER)
        frame.add(JScrollPane(noteList), BorderLayout.SOUTH)

        // Set background color for MVVM
        frame.background = Color.PINK
    }

    fun setAddButtonListener(listener: (String, String) -> Unit) {
        addButton.addActionListener { listener(titleTextField.text, contentTextField.text) }
    }

    fun setDeleteButtonListener(listener: (List<Note>) -> Unit) {
        deleteButton.addActionListener {
            val selectedIndices = noteList.selectedIndices
            if (selectedIndices.isNotEmpty()) {
                val selectedNotes = selectedIndices.map { index ->
                    val selectedNote = noteListModel.getElementAt(index)
                    val noteTitle = selectedNote.substringAfter("Title: ").substringBefore(" -")
                    val noteContent = selectedNote.substringAfter("Content: ")
                    Note(noteTitle, noteContent)
                }
                listener(selectedNotes)
            } else {
                JOptionPane.showMessageDialog(frame, "Please select one or more notes to delete.", "No Notes Selected", JOptionPane.WARNING_MESSAGE)
            }
        }
    }

    fun setNotesDisplay(notes: List<Note>) {
        noteListModel.clear()
        notes.forEach { note ->
            noteListModel.addElement("Title: ${note.title} - Content: ${note.content}")
        }
    }

    fun setSearchButtonListener(listener: (String) -> Unit) {
        searchButton.addActionListener { listener(searchTextField.text) }
    }
}

fun main() {
    // MVC Setup
    val modelMVC = NoteModel()
    val viewMVC = NoteViewMVC()
    val controllerMVC = object {
        init {
            viewMVC.addAddButtonListener { title, content ->
                modelMVC.addNote(title, content)
                viewMVC.setNotesDisplay(modelMVC.getNotes())
            }
            viewMVC.addDeleteButtonListener { notesToDelete ->
                modelMVC.deleteNotes(notesToDelete)
                viewMVC.setNotesDisplay(modelMVC.getNotes())
            }
            viewMVC.addSearchButtonListener { query ->
                val filteredNotes = modelMVC.getNotes().filter {
                    it.title.contains(query, ignoreCase = true) || it.content.contains(query, ignoreCase = true)
                }
                viewMVC.setNotesDisplay(filteredNotes)
            }
        }
    }

    // MVP Setup
    val modelMVP = NoteModel()
    val viewMVP = NoteViewMVPImpl()
    val presenterMVP = object {
        init {
            viewMVP.setAddButtonListener { title, content ->
                modelMVP.addNote(title, content)
                viewMVP.showNotes(modelMVP.getNotes())
            }
            viewMVP.setDeleteButtonListener { notesToDelete ->
                modelMVP.deleteNotes(notesToDelete)
                viewMVP.showNotes(modelMVP.getNotes())
            }
            viewMVP.setSearchButtonListener { query ->
                val filteredNotes = modelMVP.getNotes().filter {
                    it.title.contains(query, ignoreCase = true) || it.content.contains(query, ignoreCase = true)
                }
                viewMVP.showNotes(filteredNotes)
            }
        }
    }

    // MVVM Setup
    val modelMVVM = NoteModel()
    val viewMVVM = NoteViewMVVM()
    val viewModelMVVM = NoteViewModel(modelMVVM)

    viewMVVM.setAddButtonListener { title, content ->
        viewModelMVVM.addNote(title, content)
        viewMVVM.setNotesDisplay(viewModelMVVM.notes)
    }

    viewMVVM.setDeleteButtonListener { notesToDelete ->
        viewModelMVVM.deleteNotes(notesToDelete)
        viewMVVM.setNotesDisplay(viewModelMVVM.notes)
    }

    viewMVVM.setSearchButtonListener { query ->
        val filteredNotes = viewModelMVVM.searchNotes(query)
        viewMVVM.setNotesDisplay(filteredNotes)
    }

    // Setup the frames with vertical BoxLayout
    val frame = JFrame("Enhanced Note Taking App (MVC, MVP, MVVM)")
    frame.layout = BoxLayout(frame.contentPane, BoxLayout.Y_AXIS)
    frame.add(viewMVC.frame)
    frame.add(viewMVP.frame)
    frame.add(viewMVVM.frame)

    frame.setSize(900, 900)
    frame.defaultCloseOperation = JFrame.EXIT_ON_CLOSE
    frame.isVisible = true

    // Initial setup for views
    viewMVC.setNotesDisplay(modelMVC.getNotes())
    viewMVP.showNotes(modelMVP.getNotes())
    viewMVVM.setNotesDisplay(viewModelMVVM.notes)
}
