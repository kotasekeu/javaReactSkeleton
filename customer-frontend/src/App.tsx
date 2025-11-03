import React, { useState, useEffect } from 'react';
import './App.css';

// Simple router state
type AppState = 'list' | 'detail';

interface AppRouter {
  page: AppState;
  toolId?: string;
}

interface Tool {
  rowId: number;
  toolId: string;
  name: string;
  description: string;
  inventoryNumber: string;
  categoryId: string;
  pricePerDay: number;
  status: string;
  visible: boolean;
}

interface ToolsResponse {
  content: Tool[];
  totalElements: number;
  totalPages: number;
  size: number;
  number: number;
}

function App() {
  const [tools, setTools] = useState<Tool[]>([]);
  const [selectedTool, setSelectedTool] = useState<Tool | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [page, setPage] = useState(0);
  const [search, setSearch] = useState('');
  const [router, setRouter] = useState<AppRouter>({ page: 'list' });

  const API_BASE_URL = 'http://localhost:8080';

  useEffect(() => {
    if (router.page === 'list') {
      fetchTools();
    }
  }, [page, search, router.page]);

  const fetchTools = async () => {
    setLoading(true);
    try {
      let url = `${API_BASE_URL}/api/customer/tools?page=${page}&size=12`;
      if (search) {
        url += `&search=${encodeURIComponent(search)}`;
      }
      
      const response = await fetch(url);
      if (!response.ok) {
        throw new Error('Failed to fetch tools');
      }
      
      const data: ToolsResponse = await response.json();
      setTools(data.content);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'An error occurred');
    } finally {
      setLoading(false);
    }
  };

  const fetchToolDetail = async (toolId: string) => {
    setLoading(true);
    try {
      const response = await fetch(`${API_BASE_URL}/api/customer/tools/${toolId}`);
      if (!response.ok) {
        throw new Error('Failed to fetch tool details');
      }
      
      const tool: Tool = await response.json();
      setSelectedTool(tool);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'An error occurred');
    } finally {
      setLoading(false);
    }
  };

  const navigateToDetail = (toolId: string) => {
    setRouter({ page: 'detail', toolId });
    fetchToolDetail(toolId);
  };

  const navigateToList = () => {
    setRouter({ page: 'list' });
    setSelectedTool(null);
    setError(null);
  };

  const handleSearch = (e: React.FormEvent) => {
    e.preventDefault();
    setPage(0);
    fetchTools();
  };

  if (loading && (router.page === 'list' ? tools.length === 0 : !selectedTool)) {
    return (
      <div className="loading">
        <h2>Loading...</h2>
      </div>
    );
  }

  if (error) {
    return (
      <div className="error">
        <h2>Error: {error}</h2>
        <button onClick={() => router.page === 'detail' ? navigateToList() : window.location.reload()}>
          {router.page === 'detail' ? 'Back to Tools' : 'Retry'}
        </button>
      </div>
    );
  }

  // Tool Detail View
  if (router.page === 'detail' && selectedTool) {
    return (
      <div className="App">
        <header className="header">
          <h1>Asset Sphere - Tool Rental</h1>
          <p>Professional Tool Rental Service</p>
        </header>

        <main className="main">
          <section className="tool-detail">
            <button onClick={navigateToList} className="back-button">
              ← Back to Tools
            </button>
            
            <div className="tool-detail-card">
              <div className="tool-detail-header">
                <h1>{selectedTool.name}</h1>
                <span className={`status-badge ${selectedTool.status}`}>
                  {selectedTool.status}
                </span>
              </div>
              
              <div className="tool-detail-content">
                <div className="tool-description">
                  <h3>Description</h3>
                  <p>{selectedTool.description}</p>
                </div>
                
                <div className="tool-specs">
                  <h3>Specifications</h3>
                  <div className="specs-grid">
                    <div className="spec-item">
                      <label>Inventory Number:</label>
                      <span>{selectedTool.inventoryNumber}</span>
                    </div>
                    {selectedTool.serialNumber && (
                      <div className="spec-item">
                        <label>Serial Number:</label>
                        <span>{selectedTool.serialNumber}</span>
                      </div>
                    )}
                    <div className="spec-item">
                      <label>Category:</label>
                      <span>{selectedTool.category?.name || 'N/A'}</span>
                    </div>
                    {selectedTool.purchaseDate && (
                      <div className="spec-item">
                        <label>Purchase Date:</label>
                        <span>{new Date(selectedTool.purchaseDate).toLocaleDateString()}</span>
                      </div>
                    )}
                  </div>
                </div>
                
                <div className="tool-pricing">
                  <h3>Rental Information</h3>
                  <div className="price-display">
                    <span className="price">{selectedTool.pricePerDay} CZK</span>
                    <span className="price-unit">per day</span>
                  </div>
                  {selectedTool.status === 'available' && (
                    <button className="rent-button">
                      Reserve Tool
                    </button>
                  )}
                </div>
              </div>
            </div>
          </section>
        </main>

        <footer className="footer">
          <p>&copy; 2024 Asset Sphere - Professional Tool Rental</p>
        </footer>
      </div>
    );
  }

  return (
    <div className="App">
      <header className="header">
        <h1>Asset Sphere - Tool Rental</h1>
        <p>Professional Tool Rental Service</p>
      </header>

      <main className="main">
        <section className="search-section">
          <form onSubmit={handleSearch} className="search-form">
            <input
              type="text"
              placeholder="Search tools..."
              value={search}
              onChange={(e) => setSearch(e.target.value)}
              className="search-input"
            />
            <button type="submit" className="search-button">
              Search
            </button>
          </form>
        </section>

        <section className="tools-section">
          <h2>Available Tools</h2>
          {loading ? (
            <p>Loading...</p>
          ) : (
            <div className="tools-grid">
              {tools.map((tool) => (
                <div 
                  key={tool.toolId} 
                  className="tool-card clickable"
                  onClick={() => navigateToDetail(tool.toolId)}
                >
                  <h3>{tool.name}</h3>
                  <p className="tool-description">{tool.description}</p>
                  <div className="tool-details">
                    <span className="price">{tool.pricePerDay} CZK/day</span>
                    <span className="inventory">#{tool.inventoryNumber}</span>
                  </div>
                  <div className="tool-status">
                    <span className={`status-badge ${tool.status}`}>
                      {tool.status}
                    </span>
                  </div>
                  <div className="tool-actions">
                    <span className="view-details">Click for details →</span>
                  </div>
                </div>
              ))}
            </div>
          )}
        </section>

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
      </main>

      <footer className="footer">
        <p>&copy; 2024 Asset Sphere - Professional Tool Rental</p>
      </footer>
    </div>
  );
}

export default App;
