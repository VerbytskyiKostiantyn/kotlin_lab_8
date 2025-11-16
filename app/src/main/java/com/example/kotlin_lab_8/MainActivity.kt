package com.example.kotlin_lab_8

import android.graphics.Color
import android.os.Bundle
import android.view.*
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.view.ActionMode
import androidx.appcompat.widget.Toolbar

class MainActivity : AppCompatActivity() {

    private lateinit var textViewContext: TextView
    private lateinit var listView: ListView
    private var actionMode: ActionMode? = null
    private var selectedPosition = -1

    private var optionsMenuItems = mutableListOf(
        R.id.menu_home,
        R.id.menu_settings,
        R.id.menu_profile,
        R.id.menu_info,
        R.id.menu_exit
    )

    private val listData = mutableListOf("Елемент 1", "Елемент 2", "Елемент 3")
    private lateinit var adapter: ArrayAdapter<String>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)

        textViewContext = findViewById(R.id.tvContext)
        listView = findViewById(R.id.listView)

        adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, listData)
        listView.adapter = adapter

        registerForContextMenu(textViewContext)

        listView.setOnItemLongClickListener { _, _, pos, _ ->
            if (actionMode == null) {
                selectedPosition = pos
                listView.setItemChecked(pos, true)
                actionMode = startSupportActionMode(actionCallback)
            }
            true
        }
    }

    //OPTIONS MENU
    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.options_menu, menu)
        return true
    }

    override fun onPrepareOptionsMenu(menu: Menu?): Boolean {
        menu?.clear()
        optionsMenuItems.forEach { id ->
            val title = when (id) {
                R.id.menu_home -> "Головна"
                R.id.menu_settings -> "Налаштування"
                R.id.menu_profile -> "Профіль"
                R.id.menu_info -> "Інформація"
                R.id.menu_exit -> "Вихід"
                else -> ""
            }
            val icon = when (id) {
                R.id.menu_home -> R.drawable.home
                R.id.menu_settings -> R.drawable.setting
                R.id.menu_profile -> R.drawable.profile
                R.id.menu_info -> R.drawable.info
                R.id.menu_exit -> R.drawable.exit
                else -> 0
            }
            menu?.add(Menu.NONE, id, Menu.NONE, title)?.setIcon(icon)
                ?.setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS)
        }
        return super.onPrepareOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {

        if (item.itemId == R.id.menu_info) {
            showPopup(findViewById(R.id.toolbar))
        } else {
            Toast.makeText(this, item.title, Toast.LENGTH_SHORT).show()
        }
        return true
    }

    //POPUP MENU
    private fun showPopup(anchor: View) {
        val popup = PopupMenu(this, anchor)
        popup.menuInflater.inflate(R.menu.popup_menu, popup.menu)

        popup.setOnMenuItemClickListener { p ->
            when (p.itemId) {
                R.id.popup_sort_asc -> {
                    optionsMenuItems = optionsMenuItems.sorted().toMutableList()
                    invalidateOptionsMenu()
                }
                R.id.popup_sort_desc -> {
                    optionsMenuItems = optionsMenuItems.sortedDescending().toMutableList()
                    invalidateOptionsMenu()
                }
                else -> Toast.makeText(this, p.title, Toast.LENGTH_SHORT).show()
            }
            true
        }

        popup.show()
    }

    // CONTEXT MENU
    override fun onCreateContextMenu(menu: ContextMenu?, v: View?, info: ContextMenu.ContextMenuInfo?) {
        if (v?.id == R.id.tvContext) {
            menu?.setHeaderTitle("Оберіть колір тексту")
            menu?.add(0, 1, 0, "Червоний")
            menu?.add(0, 2, 0, "Зелений")
            menu?.add(0, 3, 0, "Синій")
            menu?.add(0, 4, 0, "Жовтий")
            menu?.add(0, 5, 0, "Чорний")
        }
    }

    override fun onContextItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            1 -> textViewContext.setTextColor(Color.RED)
            2 -> textViewContext.setTextColor(Color.GREEN)
            3 -> textViewContext.setTextColor(Color.BLUE)
            4 -> textViewContext.setTextColor(Color.YELLOW)
            5 -> textViewContext.setTextColor(Color.BLACK)
        }
        return true
    }

    // CONTEXTUAL ACTION MODE
    private val actionCallback = object : ActionMode.Callback {
        override fun onCreateActionMode(mode: ActionMode?, menu: Menu?): Boolean {
            menuInflater.inflate(R.menu.contextual_menu, menu)
            mode?.title = "Стиль елемента"
            return true
        }

        override fun onPrepareActionMode(mode: ActionMode?, menu: Menu?) = false

        override fun onActionItemClicked(mode: ActionMode?, item: MenuItem?): Boolean {
            if (selectedPosition == -1) return false

            val selectedView = listView.getChildAt(selectedPosition - listView.firstVisiblePosition) ?: return false

            val textView = selectedView.findViewById<TextView>(android.R.id.text1)

            when (item?.itemId) {
                R.id.ctx_bold -> textView.setTypeface(null, android.graphics.Typeface.BOLD)
                R.id.ctx_italic -> textView.setTypeface(null, android.graphics.Typeface.ITALIC)
                R.id.ctx_big -> textView.textSize = 30f
                R.id.ctx_small -> textView.textSize = 14f
                R.id.ctx_reset -> {
                    textView.textSize = 18f
                    textView.setTypeface(null, android.graphics.Typeface.NORMAL)
                }
            }

            mode?.finish()
            return true
        }

        override fun onDestroyActionMode(mode: ActionMode?) {
            actionMode = null
            selectedPosition = -1
        }
    }
}
