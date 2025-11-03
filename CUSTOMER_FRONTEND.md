# Customer Frontend - AssetSphere Inventory Page

**Date:** 2025-11-03
**Status:** ✅ COMPLETE
**Framework:** React + TypeScript + Vite
**Features:** Item listing, search, category filtering, item details

---

## Overview

Created a clean, modern customer-facing inventory management page that allows users to:
- View all items in the inventory
- Search items by name or description
- Filter items by category
- View detailed information about individual items
- See stock status and pricing information

---

## Features Implemented

### 1. **Item Listing**
- Displays items in a responsive grid layout
- Shows item name, description, category, price, and stock quantity
- Stock status badge (In Stock / Out of Stock)
- Pagination support for browsing through items
- Hover effects for better interactivity

### 2. **Search Functionality**
- Search box for finding items by name or description
- Combines search with category filtering
- Real-time search as you type
- Resets to page 0 when searching

### 3. **Category Filtering**
- Dynamic category buttons loaded from API
- "All Categories" button to show all items
- Active state styling for selected category
- Can combine category filter with search

### 4. **Item Details Page**
- Full-page view for individual items
- Shows:
  - Item name and stock status
  - Detailed description
  - Category name
  - Stock quantity
  - Price
- Back button to return to list view

### 5. **Responsive Design**
- Mobile-first approach
- Works on desktop, tablet, and mobile devices
- Flexible grid layout that adapts to screen size
- Touch-friendly buttons and interactive elements

---

## Technical Details

### Components

**App.tsx**
- Main component handling all logic
- State management for items, categories, search, filters, pagination
- API calls to backend
- Two views: List view and Detail view

**API Endpoints Used**
- `GET /api/categories/list` - Get all categories
- `GET /api/items` - Get all items (paginated)
- `GET /api/items/search` - Search items
- `GET /api/items/by-category/{id}` - Get items by category
- `GET /api/items/{id}` - Get item details

### Styling (App.css)

- Modern, clean design with blue (#2a5298) as primary color
- Responsive CSS Grid for item cards
- Smooth transitions and hover effects
- Mobile breakpoints at 768px and 480px
- Flexbox for layout

### Key TypeScript Interfaces

```typescript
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
```

---

## Running the Frontend

### Development Mode
```bash
cd customer-frontend
npm install
npm run dev
```
Access at: `http://localhost:5173`

### Production Build
```bash
npm run build
npm run preview
```

### Docker (via docker-compose)
```bash
docker-compose up -d
```
Access at: `http://localhost:3000`

---

## Environment Variables

**VITE_API_BASE_URL**
- Controls where the API requests go
- Default: `http://localhost:8080`
- Can be set in `.env` file or via docker-compose

Example in `docker-compose.yml`:
```yaml
environment:
  VITE_API_BASE_URL: http://localhost:8080
```

---

## UI/UX Features

### Visual Feedback
- Loading states with spinner messages
- Error handling with retry button
- "No items found" message when search returns empty
- Stock status badges (green for in-stock, red for out-of-stock)

### Interactive Elements
- Clickable item cards that navigate to detail view
- "View details →" hint appears on hover
- Category filter buttons with active state
- Smooth animations and transitions

### Layout
- Header with branding
- Floating filter section with search and categories
- Grid of item cards
- Pagination controls
- Footer with copyright info

---

## File Structure

```
customer-frontend/
├── src/
│   ├── App.tsx          # Main component with all logic
│   ├── App.css          # All styles
│   ├── main.tsx         # Entry point
│   └── ...
├── package.json         # Dependencies
├── vite.config.ts       # Vite configuration
└── Dockerfile           # Docker build configuration
```

---

## Integration with Backend

The frontend communicates with the backend API at:
- **Base URL:** `http://localhost:8080` (or via VITE_API_BASE_URL)
- **Endpoints Used:** `/api/items/`, `/api/categories/`

The backend must have these endpoints available for the frontend to work:
- Items CRUD operations
- Category list endpoint
- Search functionality
- Stock status tracking

---

## Browser Compatibility

- Chrome/Edge (latest)
- Firefox (latest)
- Safari (latest)
- Mobile browsers

---

## Future Enhancements

Possible additions:
1. Add to cart functionality
2. Item filtering by price range
3. Sorting options (name, price, stock)
4. User authentication
5. Wishlist/favorites
6. Item reviews and ratings
7. Advanced filtering (in-stock only, price range)

---

**Status:** Ready for deployment
**Last Updated:** 2025-11-03
