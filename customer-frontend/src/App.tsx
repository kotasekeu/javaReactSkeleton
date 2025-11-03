import React, { useState, useEffect } from 'react';
import './App.css';

// Simple router state
type AppState = 'list' | 'detail';

interface AppRouter {
  page: AppState;
  itemId?: number;
}

interface Item {
  itemId: number;
  categoryId: number;
  categoryName: string;
  name: string;
  description: string;
  price: number;
  stockQuantity: number;
  inStock: boolean;
  createdAt: string;
  updatedAt: string;
}

interface Category {
  categoryId: number;
  name: string;
  description: string;
}

interface ItemsResponse {
  content: Item[];
  pageable: {
    pageNumber: number;
    pageSize: number;
    totalElements: number;
    totalPages: number;
  };
}

interface CategoriesResponse {
  success: boolean;
  data: Category[];
}

function App() {
  const [items, setItems] = useState<Item[]>([]);
  const [selectedItem, setSelectedItem] = useState<Item | null>(null);
  const [categories, setCategories] = useState<Category[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [page, setPage] = useState(0);
  const [search, setSearch] = useState('');
  const [selectedCategory, setSelectedCategory] = useState<number | null>(null);
  const [router, setRouter] = useState<AppRouter>({ page: 'list' });

  const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080';

  useEffect(() => {
    fetchCategories();
  }, []);

  useEffect(() => {
    if (router.page === 'list') {
      fetchItems();
    }
  }, [page, search, selectedCategory, router.page]);

  const fetchCategories = async () => {
    try {
      const response = await fetch(`${API_BASE_URL}/api/categories/list`);
      if (!response.ok) throw new Error('Failed to fetch categories');
      const data: CategoriesResponse = await response.json();
      setCategories(data.data);
    } catch (err) {
      console.error('Error fetching categories:', err);
    }
  };

  const fetchItems = async () => {
    setLoading(true);
    try {
      let url = `${API_BASE_URL}/api/items?page=${page}&size=2`;

      if (search && selectedCategory) {
        url = `${API_BASE_URL}/api/items/search?search=${encodeURIComponent(search)}&categoryId=${selectedCategory}&page=${page}&size=2`;
      } else if (search) {
        url = `${API_BASE_URL}/api/items/search?search=${encodeURIComponent(search)}&page=${page}&size=2`;
      } else if (selectedCategory) {
        url = `${API_BASE_URL}/api/items/by-category/${selectedCategory}?page=${page}&size=2`;
      }

      const response = await fetch(url);
      if (!response.ok) throw new Error('Failed to fetch items');

      const data: ItemsResponse = await response.json();
      setItems(data.content);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'An error occurred');
    } finally {
      setLoading(false);
    }
  };

  const fetchItemDetail = async (itemId: number) => {
    setLoading(true);
    try {
      const response = await fetch(`${API_BASE_URL}/api/items/${itemId}`);
      if (!response.ok) throw new Error('Failed to fetch item details');

      const data = await response.json();
      setSelectedItem(data.data);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'An error occurred');
    } finally {
      setLoading(false);
    }
  };

  const navigateToDetail = (itemId: number) => {
    setRouter({ page: 'detail', itemId });
    fetchItemDetail(itemId);
  };

  const navigateToList = () => {
    setRouter({ page: 'list' });
    setSelectedItem(null);
    setError(null);
  };

  const handleSearch = (e: React.FormEvent) => {
    e.preventDefault();
    setPage(0);
  };

  const handleCategoryChange = (categoryId: number | null) => {
    setSelectedCategory(categoryId);
    setPage(0);
  };

  if (error && router.page === 'list') {
    return (
      <div className="error">
        <h2>Error: {error}</h2>
        <button onClick={() => window.location.reload()}>Retry</button>
      </div>
    );
  }

  // Item Detail View
  if (router.page === 'detail' && selectedItem) {
    return (
      <div className="App">
        <header className="header">
          <h1>AssetSphere</h1>
          <p>Inventory Management System</p>
        </header>

        <main className="main">
          <section className="item-detail">
            <button onClick={navigateToList} className="back-button">
              ← Back to Items
            </button>

            <div className="item-detail-card">
              <div className="item-detail-header">
                <h1>{selectedItem.name}</h1>
                <span className={`stock-badge ${selectedItem.inStock ? 'in-stock' : 'out-of-stock'}`}>
                  {selectedItem.inStock ? 'In Stock' : 'Out of Stock'}
                </span>
              </div>

              <div className="item-detail-content">
                <div className="item-description">
                  <h3>Description</h3>
                  <p>{selectedItem.description}</p>
                </div>

                <div className="item-specs">
                  <h3>Item Information</h3>
                  <div className="specs-grid">
                    <div className="spec-item">
                      <label>Category:</label>
                      <span>{selectedItem.categoryName}</span>
                    </div>
                    <div className="spec-item">
                      <label>Stock Quantity:</label>
                      <span>{selectedItem.stockQuantity} units</span>
                    </div>
                    <div className="spec-item">
                      <label>Price:</label>
                      <span>${selectedItem.price.toFixed(2)}</span>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </section>
        </main>

        <footer className="footer">
          <p>&copy; 2024 AssetSphere - Inventory Management</p>
        </footer>
      </div>
    );
  }

  return (
    <div className="App">
      <header className="header">
        <h1>AssetSphere</h1>
        <p>Inventory Management System</p>
      </header>

      <main className="main">
        <section className="filter-section">
          <div className="filter-controls">
            <form onSubmit={handleSearch} className="search-form">
              <input
                type="text"
                placeholder="Search items..."
                value={search}
                onChange={(e) => setSearch(e.target.value)}
                className="search-input"
              />
              <button type="submit" className="search-button">
                Search
              </button>
            </form>

            <div className="category-filter">
              <button
                className={`category-btn ${selectedCategory === null ? 'active' : ''}`}
                onClick={() => handleCategoryChange(null)}
              >
                All Categories
              </button>
              {categories.map((category) => (
                <button
                  key={category.categoryId}
                  className={`category-btn ${selectedCategory === category.categoryId ? 'active' : ''}`}
                  onClick={() => handleCategoryChange(category.categoryId)}
                >
                  {category.name}
                </button>
              ))}
            </div>
          </div>
        </section>

        <section className="items-section">
          <h2>Inventory</h2>
          {loading && items.length === 0 ? (
            <div className="loading"><p>Loading items...</p></div>
          ) : items.length === 0 ? (
            <div className="no-items"><p>No items found</p></div>
          ) : (
            <div className="items-grid">
              {items.map((item) => (
                <div
                  key={item.itemId}
                  className="item-card clickable"
                  onClick={() => navigateToDetail(item.itemId)}
                >
                  <div className="item-card-header">
                    <h3>{item.name}</h3>
                    <span className={`stock-badge ${item.inStock ? 'in-stock' : 'out-of-stock'}`}>
                      {item.inStock ? 'In Stock' : 'Out of Stock'}
                    </span>
                  </div>
                  <p className="item-description">{item.description}</p>
                  <div className="item-info">
                    <span className="category">{item.categoryName}</span>
                    <span className="price">${item.price.toFixed(2)}</span>
                  </div>
                  <div className="item-stock">
                    <span>Stock: {item.stockQuantity} units</span>
                  </div>
                  <div className="item-actions">
                    <span className="view-details">View details →</span>
                  </div>
                </div>
              ))}
            </div>
          )}
        </section>

        {!loading && items.length > 0 && (
          <section className="pagination">
            <button
              onClick={() => setPage(Math.max(0, page - 1))}
              disabled={page === 0}
              className="pagination-btn"
            >
              Previous
            </button>
            <span className="page-info">Page {page + 1}</span>
            <button
              onClick={() => setPage(page + 1)}
              className="pagination-btn"
            >
              Next
            </button>
          </section>
        )}
      </main>

      <footer className="footer">
        <p>&copy; 2024 AssetSphere - Inventory Management</p>
      </footer>
    </div>
  );
}

export default App;
