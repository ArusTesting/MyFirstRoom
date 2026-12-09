package ariel.paba.myfirstroom

import android.os.Bundle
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

    val DB = NoteRoomDatabase.getDatabase(context = this)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTambahDataBinding.inflate(layoutInflater)
        setContentView(binding.root)

        var tanggal: String = getCurrentDate()
        binding.btnTambah.setOnClickListener {
            CoroutineScope(context = Dispatchers.IO).async {
                DB.noteDao().insert(
                    Note(
                        id = 0,
                        judul = binding.etJudul.text.toString(),
                        deskripsi = binding.etDeskripsi.text.toString(),
                        tanggal = tanggal
                    )
                )
                withContext(Dispatchers.Main) {
                    finish()
                }
            }
        }
    }
}