package ariel.paba.myfirstroom

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import ariel.paba.myfirstroom.database.Note
import ariel.paba.myfirstroom.database.NoteRoomDatabase
import ariel.paba.myfirstroom.databinding.ActivityTambahDataBinding
import ariel.paba.myfirstroom.helper.DateHelper.getCurrentDate
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.withContext

class TambahData : AppCompatActivity() {
    private lateinit var binding: ActivityTambahDataBinding
    var iID: Int = 0
    var iAddEdit: Int = 0

    val DB = NoteRoomDatabase.getDatabase(context = this)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTambahDataBinding.inflate(layoutInflater)
        setContentView(binding.root)
        iID = intent.getIntExtra("noteId", 0)
        iAddEdit = intent.getIntExtra("addEdit", 0)

        var tanggal: String = getCurrentDate()

        if (iAddEdit == 0) {
            binding.btnTambah.visibility = View.VISIBLE
            binding.btnUpdate.visibility = View.GONE
            binding.etJudul.isEnabled = true
        } else {
            binding.btnTambah.visibility = View.GONE
            binding.btnUpdate.visibility = View.VISIBLE
            binding.etJudul.isEnabled = false

            CoroutineScope(Dispatchers.IO).async {
                val noteItem: Note = DB.noteDao().getNote(iID)
                binding.etJudul.setText(noteItem.judul)
                binding.etDeskripsi.setText(noteItem.deskripsi)
            }
        }

        binding.btnUpdate.setOnClickListener {
            CoroutineScope(context = Dispatchers.IO).async {
                DB.noteDao().update(
                    isi_judul = binding.etJudul.text.toString(),
                    isi_deskripsi = binding.etDeskripsi.text.toString(),
                    isi_id = iID
                )
                withContext(Dispatchers.Main) {
                    finish()
                }
            }
        }
    }
}