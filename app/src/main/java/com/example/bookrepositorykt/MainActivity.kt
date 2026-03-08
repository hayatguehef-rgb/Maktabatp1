package com.example.bookrepositorykt

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = Color(0xFFFFF0F5)
            ) {
                BookScreen()
            }
        }
    }
}

data class Book(
    val isbn: String,
    val title: String,
    val nbPages: Int
)

private val booksList = listOf(
    Book("978-0-13-235088-4", "Clean Code", 464),
    Book("978-0-201-61622-4", "The Pragmatic Programmer", 352),
    Book("978-0-13-110362-7", "The C Programming Language", 272),
    Book("978-0-596-52068-7", "Head First Design Patterns", 694),
    Book("978-1-61372-002-0", "Kotlin in Action", 360),
    Book("978-0-262-03384-8", "Introduction to Algorithms", 1312),
    Book("978-0-13-468599-1", "Effective Java", 416),
    Book("978-0-596-00027-1", "Learning SQL", 338),
    Book("978-1-491-94600-8", "Android Programming: The Big Nerd Ranch Guide", 624),
    Book("978-1-59327-584-6", "Automate the Boring Stuff with Python", 592)
)

class BookRepository {
    fun getBooks(): List<Book> = booksList

    fun getLongBooks(): List<Book> {
        return booksList.filter { it.nbPages > 400 }
    }
}

class BookViewModel {

    private val repository = BookRepository()

    var books = mutableStateOf(repository.getBooks())
        private set

    val totalPages: Int
        get() = books.value.sumOf { it.nbPages }

    fun showLongBooks() {
        books.value = repository.getLongBooks()
    }

    fun showAllBooks() {
        books.value = repository.getBooks()
    }

    // ✅ دالة البحث حسب الاسم
    fun filterBooks(query: String) {
        books.value = if (query.isBlank()) {
            repository.getBooks()
        } else {
            repository.getBooks().filter {
                it.title.contains(query, ignoreCase = true)
            }
        }
    }
}

@Composable
fun BookScreen() {

    val viewModel = remember { BookViewModel() }
    val books by viewModel.books

    var searchQuery by remember { mutableStateOf("") }

    Column(modifier = Modifier.padding(16.dp)) {

        // 🔹 حقل البحث
        TextField(
            value = searchQuery,
            onValueChange = { query ->
                searchQuery = query
                viewModel.filterBooks(query)
            },
            label = { Text("Search by title") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        // ✅ عدد الكتب
        Text(
            text = "Total Books: ${books.size}",
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = Color(0xFFD81B60)
        )

        Spacer(modifier = Modifier.height(4.dp))

        // ✅ مجموع الصفحات
        Text(
            text = "Total Pages: ${viewModel.totalPages}",
            fontSize = 16.sp,
            color = Color(0xFFAD1457)
        )

        Spacer(modifier = Modifier.height(12.dp))

        // 🔹 أزرار الفلترة
        Row {
            Button(
                onClick = { viewModel.showAllBooks() },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFF48FB1)
                )
            ) {
                Text("All Books")
            }

            Spacer(modifier = Modifier.width(8.dp))

            Button(
                onClick = { viewModel.showLongBooks() },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFEC407A)
                )
            ) {
                Text("400+ Pages")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 🔹 قائمة الكتب
        LazyColumn {
            items(books) { book ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFFFE4EC)
                    ),
                    elevation = CardDefaults.cardElevation(8.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {

                        Text(
                            text = book.title,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = Color(0xFFD81B60)
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "ISBN: ${book.isbn}",
                            color = Color(0xFFAD1457)
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "Number of pages: ${book.nbPages}",
                            color = Color(0xFF880E4F),
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}