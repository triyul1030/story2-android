package com.dicoding.intermediate.storyapp.ui.activity

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import androidx.activity.viewModels
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import androidx.paging.LoadState
import androidx.recyclerview.widget.LinearLayoutManager
import com.dicoding.intermediate.storyapp.R
import com.dicoding.intermediate.storyapp.databinding.ActivityMainBinding
import com.dicoding.intermediate.storyapp.ui.adapter.LoadingStateAdapter
import com.dicoding.intermediate.storyapp.ui.adapter.StoryAdapter
import com.dicoding.intermediate.storyapp.ui.provider.ViewModelFactory
import com.dicoding.intermediate.storyapp.ui.viewmodel.MainViewModel
import com.google.android.material.appbar.MaterialToolbar
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    private val viewModel: MainViewModel by viewModels { ViewModelFactory.getInstance(this) }
    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.rvStory.layoutManager = LinearLayoutManager(this)

        showLoading(true)
        viewModel.getSession().observe(this) { user ->
            if (!user.isLogin) {
                startActivity(Intent(this, IntroActivity::class.java))
                finish()
            }
            getData(user.token)
        }

        binding.fabAddStory.setOnClickListener {
            val intent = Intent(this@MainActivity, UploadActivity::class.java)
            startActivity(intent)
        }

        val toolbar = findViewById<MaterialToolbar>(R.id.mtbStoryApp)
        setSupportActionBar(toolbar)
    }

    private fun getData(token: String) {
        val adapter = StoryAdapter()
        binding.rvStory.adapter = adapter.withLoadStateFooter(
            footer = LoadingStateAdapter {
                adapter.retry()
            }
        )
        adapter.addLoadStateListener { loadState ->
            binding.pbStory.isVisible = loadState.source.refresh is LoadState.Loading
        }

        viewModel.getAllStory(token).observe(this) {
            lifecycleScope.launch {
                adapter.submitData(lifecycle, it)
            }
            showLoading(false)
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        val inflater = menuInflater
        inflater.inflate(R.menu.menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == R.id.iSignOut) {
            viewModel.signOut()
        }

        if (item.itemId == R.id.iMap) {
            val intent = Intent(this@MainActivity, MapActivity::class.java)
            startActivity(intent)
        }
        return super.onOptionsItemSelected(item)
    }

    private fun showLoading(isLoading: Boolean) {
        binding.pbStory.visibility = if (isLoading) View.VISIBLE else View.GONE
    }
}