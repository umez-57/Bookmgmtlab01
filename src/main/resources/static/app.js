// Book Management System - Frontend JavaScript
const API_BASE_URL = 'http://localhost:8080/api/books';

// Global variables
let allBooks = [];
let currentBookId = null;

// DOM elements
const booksTableBody = document.getElementById('booksTableBody');
const loading = document.getElementById('loading');
const searchInput = document.getElementById('searchInput');
const successAlert = document.getElementById('successAlert');
const errorAlert = document.getElementById('errorAlert');
const successMessage = document.getElementById('successMessage');
const errorMessage = document.getElementById('errorMessage');

// Initialize the application
document.addEventListener('DOMContentLoaded', function() {
    loadBooks();
    setupEventListeners();
});

// Setup event listeners
function setupEventListeners() {
    // Search on Enter key
    searchInput.addEventListener('keypress', function(e) {
        if (e.key === 'Enter') {
            searchBooks();
        }
    });
}

// API utility functions
async function apiRequest(url, options = {}) {
    try {
        const response = await fetch(url, {
            headers: {
                'Content-Type': 'application/json',
                ...options.headers
            },
            ...options
        });

        if (!response.ok) {
            const errorData = await response.json().catch(() => ({ message: 'Network error' }));
            throw new Error(errorData.message || `HTTP ${response.status}: ${response.statusText}`);
        }

        // Check if response has content before trying to parse JSON
        const contentType = response.headers.get('content-type');
        const contentLength = response.headers.get('content-length');
        
        // If it's a DELETE request or has no content, don't try to parse JSON
        if (options.method === 'DELETE' || contentLength === '0' || !contentType?.includes('application/json')) {
            return null;
        }

        return await response.json();
    } catch (error) {
        console.error('API Request failed:', error);
        throw error;
    }
}

// Load all books
async function loadBooks() {
    showLoading(true);
    try {
        allBooks = await apiRequest(API_BASE_URL);
        displayBooks(allBooks);
        updateStatistics(allBooks);
        showSuccess('Books loaded successfully!');
    } catch (error) {
        showError('Failed to load books: ' + error.message);
        displayBooks([]);
    } finally {
        showLoading(false);
    }
}

// Search books
async function searchBooks() {
    const query = searchInput.value.trim();
    if (!query) {
        displayBooks(allBooks);
        return;
    }

    showLoading(true);
    try {
        // Search by title first
        let results = await apiRequest(`${API_BASE_URL}/search/title?title=${encodeURIComponent(query)}`);

        // If no results, try searching by author
        if (results.length === 0) {
            results = await apiRequest(`${API_BASE_URL}/search/author?author=${encodeURIComponent(query)}`);
        }

        // If still no results, try searching by ISBN
        if (results.length === 0) {
            try {
                const bookByIsbn = await apiRequest(`${API_BASE_URL}/isbn/${query}`);
                results = [bookByIsbn];
            } catch (e) {
                results = [];
            }
        }

        displayBooks(results);
        showSuccess(`Found ${results.length} book(s) for "${query}"`);
    } catch (error) {
        showError('Search failed: ' + error.message);
    } finally {
        showLoading(false);
    }
}

// Display books in the table
function displayBooks(books) {
    booksTableBody.innerHTML = '';

    if (books.length === 0) {
        booksTableBody.innerHTML = `
            <tr>
                <td colspan="9" class="text-center py-5">
                    <i class="fas fa-book-open fa-3x text-muted mb-3"></i>
                    <h5 class="text-muted">No books found</h5>
                    <p class="text-muted">Try adding some books or adjusting your search.</p>
                </td>
            </tr>
        `;
        return;
    }

    books.forEach(book => {
        const row = document.createElement('tr');

        const stockBadge = book.stockQuantity <= 5
            ? '<span class="badge bg-danger">Low Stock</span>'
            : '<span class="badge bg-success">In Stock</span>';

        row.innerHTML = `
            <td>${book.id}</td>
            <td>
                <strong>${book.title}</strong>
                ${book.description ? `<br><small class="text-muted">${book.description}</small>` : ''}
            </td>
            <td>${book.author}</td>
            <td><code>${book.isbn}</code></td>
            <td><span class="badge bg-primary">${book.genre}</span></td>
            <td>$${book.price.toFixed(2)}</td>
            <td>
                ${book.stockQuantity}
                ${stockBadge}
            </td>
            <td>${book.publishedYear}</td>
            <td>
                <div class="btn-group" role="group">
                    <button class="btn btn-sm btn-outline-primary" onclick="viewBook(${book.id})" title="View Details">
                        <i class="fas fa-eye"></i>
                    </button>
                    <button class="btn btn-sm btn-outline-warning" onclick="editBook(${book.id})" title="Edit Book">
                        <i class="fas fa-edit"></i>
                    </button>
                    <button class="btn btn-sm btn-outline-danger" onclick="showDeleteModal(${book.id}, '${book.title}')" title="Delete Book">
                        <i class="fas fa-trash"></i>
                    </button>
                </div>
            </td>
        `;

        booksTableBody.appendChild(row);
    });
}

// Update statistics
function updateStatistics(books) {
    const totalBooks = books.length;
    const totalValue = books.reduce((sum, book) => sum + (book.price * book.stockQuantity), 0);
    const uniqueGenres = new Set(books.map(book => book.genre)).size;
    const lowStock = books.filter(book => book.stockQuantity <= 5).length;

    document.getElementById('totalBooks').textContent = totalBooks;
    document.getElementById('totalValue').textContent = `$${totalValue.toFixed(2)}`;
    document.getElementById('uniqueGenres').textContent = uniqueGenres;
    document.getElementById('lowStock').textContent = lowStock;
}

// Show add book modal
function showAddBookModal() {
    document.getElementById('modalTitle').innerHTML = '<i class="fas fa-plus"></i> Add New Book';
    document.getElementById('bookForm').reset();
    document.getElementById('bookId').value = '';
    currentBookId = null;

    const modal = new bootstrap.Modal(document.getElementById('bookModal'));
    modal.show();
}

// Edit book
async function editBook(id) {
    try {
        const book = await apiRequest(`${API_BASE_URL}/${id}`);

        document.getElementById('modalTitle').innerHTML = '<i class="fas fa-edit"></i> Edit Book';
        document.getElementById('bookId').value = book.id;
        document.getElementById('title').value = book.title;
        document.getElementById('author').value = book.author;
        document.getElementById('isbn').value = book.isbn;
        document.getElementById('price').value = book.price;
        document.getElementById('publishedYear').value = book.publishedYear;
        document.getElementById('genre').value = book.genre;
        document.getElementById('stockQuantity').value = book.stockQuantity;
        document.getElementById('description').value = book.description || '';

        currentBookId = id;
        const modal = new bootstrap.Modal(document.getElementById('bookModal'));
        modal.show();
    } catch (error) {
        showError('Failed to load book details: ' + error.message);
    }
}

// Save book (create or update)
async function saveBook() {
    const formData = {
        title: document.getElementById('title').value.trim(),
        author: document.getElementById('author').value.trim(),
        isbn: document.getElementById('isbn').value.trim(),
        price: parseFloat(document.getElementById('price').value),
        publishedYear: parseInt(document.getElementById('publishedYear').value),
        genre: document.getElementById('genre').value.trim(),
        stockQuantity: parseInt(document.getElementById('stockQuantity').value) || 0,
        description: document.getElementById('description').value.trim()
    };

    // Basic validation
    if (!formData.title || !formData.author || !formData.isbn || !formData.price || !formData.publishedYear || !formData.genre) {
        showError('Please fill in all required fields.');
        return;
    }

    try {
        if (currentBookId) {
            // Update existing book
            await apiRequest(`${API_BASE_URL}/${currentBookId}`, {
                method: 'PUT',
                body: JSON.stringify(formData)
            });
            showSuccess('Book updated successfully!');
        } else {
            // Create new book
            await apiRequest(API_BASE_URL, {
                method: 'POST',
                body: JSON.stringify(formData)
            });
            showSuccess('Book added successfully!');
        }

        // Close modal and reload books
        const modal = bootstrap.Modal.getInstance(document.getElementById('bookModal'));
        modal.hide();
        loadBooks();
    } catch (error) {
        showError('Failed to save book: ' + error.message);
    }
}

// Show delete confirmation modal
function showDeleteModal(id, title) {
    document.getElementById('deleteBookTitle').textContent = title;
    currentBookId = id;

    const modal = new bootstrap.Modal(document.getElementById('deleteModal'));
    modal.show();
}

// Delete book
async function deleteBook() {
    try {
        console.log('Deleting book with ID:', currentBookId);
        
        const result = await apiRequest(`${API_BASE_URL}/${currentBookId}`, {
            method: 'DELETE'
        });

        console.log('Delete result:', result);
        showSuccess('Book deleted successfully!');

        // Close modal and reload books
        const modal = bootstrap.Modal.getInstance(document.getElementById('deleteModal'));
        modal.hide();
        loadBooks();
    } catch (error) {
        console.error('Delete error:', error);
        showError('Failed to delete book: ' + error.message);
    }
}

// View book details (placeholder for future enhancement)
function viewBook(id) {
    showSuccess('View book details feature coming soon! Book ID: ' + id);
}

// Utility functions
function showLoading(show) {
    loading.style.display = show ? 'block' : 'none';
}

function showSuccess(message) {
    successMessage.textContent = message;
    successAlert.style.display = 'block';
    errorAlert.style.display = 'none';

    // Auto-hide after 5 seconds
    setTimeout(() => {
        hideAlert('successAlert');
    }, 5000);
}

function showError(message) {
    errorMessage.textContent = message;
    errorAlert.style.display = 'block';
    successAlert.style.display = 'none';

    // Auto-hide after 5 seconds
    setTimeout(() => {
        hideAlert('errorAlert');
    }, 5000);
}

function hideAlert(alertId) {
    document.getElementById(alertId).style.display = 'none';
}

// Handle Enter key in search
document.getElementById('searchInput').addEventListener('keypress', function(e) {
    if (e.key === 'Enter') {
        searchBooks();
    }
});
