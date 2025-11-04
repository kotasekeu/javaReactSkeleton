# Customer Frontend - AssetSphere

The Customer Frontend is a public-facing React application that allows users to browse and search the inventory of assets and tools. This is a read-only interface with no authentication requirements, designed for customers and general users to explore available items.

## Features

### Item Browsing
- **List All Items**: Browse complete inventory with pagination (2 items per page)
- **Item Cards**: Display items in a grid layout showing:
  - Item name and description
  - Category
  - Price
  - Stock quantity
  - In-stock/Out-of-stock status
- **Clickable Cards**: Click any item card to view full details
- **Responsive Grid**: Adapts to different screen sizes

### Search Functionality
- **Full-text Search**: Search items by name or description
- **Real-time Filtering**: Results update as you search
- **Search Submit**: Press enter or click search button to execute search
- **Clear Search**: Reset search field to view all items again

### Category Filtering
- **Filter by Category**: Quick filter buttons for each category
- **"All Categories" Button**: Reset filter to view all items
- **Active State**: Visual indication of selected category
- **Dynamic Categories**: Category list loaded from backend

### Item Details Page
- **Full Item Information**:
  - Item name and full description
  - Category name
  - Price (formatted currency)
  - Stock quantity
  - In-stock/Out-of-stock status
  - Creation and update timestamps
- **Back Navigation**: Easy navigation back to item list
- **Stock Status**: Clear visual indicator of availability

### Error Handling
- **Network Error Display**: User-friendly error messages if API fails
- **Retry Functionality**: Button to retry failed requests
- **Loading States**: Visual loading indicator while fetching data
- **No Results Message**: Clear message when search returns no items

## Technical Stack

- **Framework**: React 19 with TypeScript
- **Styling**: Custom CSS with modern design
- **Routing**: Simple state-based routing (no React Router)
- **HTTP Client**: Fetch API
- **Build Tool**: Vite
- **Package Manager**: npm

## Project Structure

```
customer-frontend/
├── src/
│   ├── App.tsx              # Main application component with all logic
│   ├── App.css              # All styles and responsive design
│   ├── main.tsx             # Application entry point
│   └── index.css            # Base styles
├── public/                  # Static assets
├── package.json             # Dependencies
├── vite.config.ts          # Vite configuration
├── tsconfig.json           # TypeScript configuration
└── README.md               # This file
```

## Getting Started

### Prerequisites
- Node.js 18+ and npm
- Backend API running on localhost:8080 (or configured via VITE_API_BASE_URL)
- Docker Compose (for full stack setup)

### Installation

```bash
# Install dependencies
npm install

# Start development server
npm run dev

# Build for production
npm run build

# Preview production build
npm run preview
```

### Environment Configuration

Create a `.env` file in the customer-frontend directory:

```env
VITE_API_BASE_URL=http://localhost:8080
```

Or set via docker-compose environment variable.

## User Interface

### Header
- **Application Title**: "AssetSphere"
- **Subtitle**: "Inventory Management System"
- **Responsive**: Maintains visibility on all screen sizes

### Filter Section
- **Search Box**: Text input for full-text search
- **Category Buttons**: Dynamic buttons for each category
- **"All Categories"**: Reset button to view all items

### Items Grid
- **Responsive Layout**: 1-4 columns depending on screen size
- **Item Card Display**:
  - Item name in bold
  - Stock status badge (green for in-stock, red for out-of-stock)
  - Description preview
  - Category tag
  - Price in USD
  - Stock quantity
  - "View details →" call-to-action
- **Hover Effect**: Cards highlight on hover to indicate interactivity

### Pagination
- **Previous/Next Buttons**: Navigate between pages
- **Page Counter**: Shows current page number
- **Disabled State**: Previous button disabled on first page

### Detail Page
- **Back Button**: Navigation back to item list
- **Item Card**: Large detail card with all information
- **Stock Badge**: Prominent stock status indicator
- **Specifications Grid**: Organized layout of item information

### Footer
- **Copyright Information**: Static footer on all pages

## API Endpoints Used

### Categories
- `GET /api/categories/list` - Get all categories (no pagination)

### Items
- `GET /api/items?page=0&size=2` - List all items with pagination
- `GET /api/items/search?search=term&page=0&size=2` - Search items by name/description
- `GET /api/items/by-category/:categoryId?page=0&size=2` - Filter items by category
- `GET /api/items/:id` - Get single item details

## State Management

The application uses React hooks for state management:

```typescript
// Core state
items: Item[]              // Current page of items
selectedItem: Item | null  // Currently viewed item detail
categories: Category[]     // All available categories
loading: boolean          // API request loading state
error: string | null      // Error message if any
page: number              // Current page number
search: string            // Current search query
selectedCategory: number | null  // Selected category filter
router: AppRouter         // Current route (list or detail)
```

## Data Flow

1. **App Load**: Fetch all categories
2. **List View**: Fetch items based on current page, search, and category filter
3. **Search**: Update search state → triggers item re-fetch → reset to page 0
4. **Category Filter**: Update selected category → triggers item re-fetch → reset to page 0
5. **Detail View**: Fetch single item when user clicks card → navigate to detail page
6. **Back to List**: Return to last page of list view

## Styling

### Color Scheme
- **Primary**: Professional blue (navigation, buttons)
- **Success**: Green (in-stock badge)
- **Error**: Red (out-of-stock badge)
- **Background**: Light gray (#f5f5f5)
- **Text**: Dark gray (#333)

### Responsive Breakpoints
- **Mobile**: Single column layout
- **Tablet**: 2 columns
- **Desktop**: 3-4 columns
- **Large screens**: 4+ columns

### Interactive Elements
- **Buttons**: Hover effects, color transitions
- **Cards**: Shadow on hover, cursor pointer
- **Links**: Underline on hover
- **Forms**: Focus states for accessibility

## Search & Filter Behavior

### Search Logic
```
If search AND category selected:
  → Search within category

If search only:
  → Search all categories

If category selected only:
  → Show all items in category

If neither:
  → Show all items
```

### Pagination
- **Items Per Page**: 2 (configured in App.tsx)
- **Page Index**: 0-based (first page = page 0)
- **Reset on Filter Change**: Any filter change resets to page 0

## Performance Considerations

- **Lazy Categories**: Categories loaded once on app startup
- **Pagination**: Only 2 items per page loaded at a time
- **Search Debouncing**: Search field updates immediately (debounce could be added)
- **Image Optimization**: No images currently (could be added)

## Browser Compatibility

- **Chrome**: Full support
- **Firefox**: Full support
- **Safari**: Full support
- **Edge**: Full support
- **Mobile Browsers**: Full responsive support

## Security Notes

- **No Authentication Required**: This is a public interface
- **Read-Only Access**: No data modification possible
- **No Sensitive Data**: No user credentials or private information displayed
- **Safe API Calls**: Only GET requests to public endpoints

## Troubleshooting

### Items not loading
- Verify backend API is running: `curl http://localhost:8080/api/items?page=0&size=2`
- Check VITE_API_BASE_URL environment variable
- Check browser console for network errors

### Categories not showing
- Verify categories exist in database
- Check API endpoint: `curl http://localhost:8080/api/categories/list`

### Search not working
- Type in search box and press Enter or click Search button
- Verify item names/descriptions match search terms
- Check that results are showing in item list

### Page not displaying
- Check browser console for JavaScript errors
- Verify Vite dev server is running: `npm run dev`
- Clear browser cache and refresh

### Pagination issues
- Next button disabled when on last page
- Previous button disabled when on first page
- Page resets to 1 when search or filter changes

## Future Enhancements

- **Advanced Filtering**: Filter by price range, stock status
- **Sorting Options**: Sort by name, price, newest items
- **Product Images**: Add item images/photos
- **Wishlist**: Save favorite items to wishlist
- **Shopping Cart**: Add items to cart (requires backend changes)
- **User Reviews**: Customer ratings and reviews
- **Stock Notifications**: Alert when item is back in stock
- **Multiple Languages**: Internationalization support
- **Dark Mode**: Dark theme option
- **Mobile App**: Native mobile application

## Development Notes

### Adding New Features

To add a new filter or feature:

1. Add state variable: `const [newFilter, setNewFilter] = useState(...)`
2. Update URL building in fetchItems() function
3. Add UI element to filter section
4. Update useEffect dependency array if needed

### Modifying Styling

All styling is in `App.css`. Key classes:
- `.App` - Main container
- `.header` - Header section
- `.filter-section` - Search and category filters
- `.items-grid` - Item grid layout
- `.item-card` - Individual item card
- `.pagination` - Pagination controls
- `.item-detail` - Detail page layout

### API Changes

If backend API endpoints change:

1. Update URL in fetchCategories()
2. Update URL building logic in fetchItems()
3. Update fetchItemDetail() endpoint
4. Update data interfaces at top of App.tsx

## License

Part of the AssetSphere project.
