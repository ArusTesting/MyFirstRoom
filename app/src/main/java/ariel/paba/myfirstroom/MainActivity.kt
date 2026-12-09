package ariel.paba.myfirstroom

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doOnTextChanged
import androidx.recyclerview.widget.LinearLayoutManager
import ariel.paba.myfirstroom.adapter.adapterNote
import ariel.paba.myfirstroom.database.Note
import ariel.paba.myfirstroom.database.NoteRoomDatabase
import ariel.paba.myfirstroom.databinding.ActivityMainBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var DB: NoteRoomDatabase
    private lateinit var adapterN: adapterNote
    private var arNote: MutableList<Note> = mutableListOf()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        DB = NoteRoomDatabase.getDatabase(this)

        adapterN = adapterNote(arNote)

        adapterN.setOnItemClickCallBack(
            object : adapterNote.OnItemClickCallback {
                override fun delData(note: Note) {
                    CoroutineScope(context = Dispatchers.IO).async {
                        DB.noteDao().delete(note)
                        val note = DB.noteDao().selectAll()
                        Log.d("data ROOM", note.toString())

                        withContext(Dispatchers.Main) {
                            adapterN.isiData(note)
                        }
                    }
                }
            }
        )

        binding.rvNotes.layoutManager = LinearLayoutManager(this)
        binding.rvNotes.adapter = adapterN

        binding.fabAdd.setOnClickListener {
            startActivity(Intent(this, TambahData::class.java))
        }

        binding.etSearch.doOnTextChanged { text, start, before, count ->
            val filter = text?.toString().orEmpty().trim()
            val hasilFilter = if (filter.isEmpty()) {
                arNote
            } else {
                arNote.filter { item ->
                    item.judul.orEmpty().contains(
                        other = filter,
                        ignoreCase = true) ||
                            item.deskripsi.orEmpty().contains(
                                other = filter,
                                ignoreCase = true)
                }
            }
            adapterN.isiData(hasilFilter)
        }
    }

    override fun onStart() {
        super.onStart()

        CoroutineScope(context = Dispatchers.Main).async {
            arNote = DB.noteDao().selectAll()

            Log.d("data ROOM", arNote.toString())

            adapterN.isiData(arNote)
        }
    }
}