# Customer Frontend - Inventory Browse (React)

React app at http://localhost:3000. Public inventory browser - no login needed.

Tech: React 19 + TypeScript. Calls backend API at http://localhost:8080.

## Quick Start

```bash
# Docker (from project root)
docker-compose up -d
# App at http://localhost:3000

# Local development
cd customer-frontend
npm install
npm run dev
# App at http://localhost:3000
```

## File Structure

```
src/
├── App.tsx        ← Everything is here (pages, logic, state)
├── App.css        ← All styling
├── main.tsx       ← Entry point
└── index.css      ← Base styles
```

Single-file app. All components, routing, and logic in `App.tsx`.

## What to Edit

### Change UI / Add New Component
Edit: `src/App.tsx`
- All page content defined here
- Current state shows: search box, category filter, item grid, pagination
- Add new UI elements anywhere in the JSX

### Change Styling / Colors / Layout
Edit: `src/App.css`
- All CSS is here
- Classes like `.items-grid`, `.item-card`, `.header`
- Media queries for responsive design

### Change Items Per Page
Edit: `src/App.tsx`
- Find: `const ITEMS_PER_PAGE = 2;`
- Change 2 to whatever you want

### Add New Filter / Search Field
Edit: `src/App.tsx`
1. Add state: `const [newFilter, setNewFilter] = useState('')`
2. Add input in JSX
3. Add filter to API URL in fetchItems(): `&myFilter=${newFilter}`

### Call Different API Endpoint
Edit: `src/App.tsx`
- Find `fetchItems()` function
- Change URL in fetch call
- Update data parsing if response format different

### Change API Base URL
Edit: `.env` in customer-frontend root
```
VITE_API_BASE_URL=http://localhost:8080
```

Or set in `docker-compose.yml`

## Current API Calls

All in `App.tsx`:

```typescript
// Load categories on startup
GET /api/categories/list

// Load items (with pagination, search, category filter)
GET /api/items?page=0&size=2&search=...&categoryId=...

// Load one item for detail page
GET /api/items/{id}
```

## Data Structure

What API returns for an item:
```typescript
{
  itemId: number,
  name: string,
  description: string,
  price: number,
  stockQuantity: number,
  category: { categoryId: number, name: string },
  createdAt: string,
  updatedAt: string
}
```

## Common Tasks

**Add "in stock" filter:**
- Add checkbox in filter section
- Add to URL: `&inStock=true`
- Backend needs to support this (or filter client-side)

**Change item card layout:**
- Edit `.item-card` CSS
- Or add/remove fields in JSX

**Add sorting:**
- Add dropdown for sort options
- Add to URL: `&sort=price&direction=asc`

**Change pagination:**
- Edit `ITEMS_PER_PAGE` constant
- Or change button labels

**Change header text/logo:**
- Edit JSX in App.tsx header section

## Special Files

### `vite.config.ts`
Build tool. Don't touch unless you need specific webpack behavior.

### `eslint.config.js`
Code linter rules. Change if you want different linting style.

### `tsconfig.json`
TypeScript config. Usually don't touch.

### `package.json`
Dependencies (npm libraries).
- Add new library: `npm install library-name`
- Then rebuild

## How It Works

1. **Page loads**
   - Load all categories from API
   - Load first page of items

2. **User searches**
   - Type in search box → state updates
   - Press Enter → fetch items with search query
   - Page resets to 0

3. **User clicks category**
   - Category state updates
   - Fetch items for that category
   - Page resets to 0

4. **User clicks item card**
   - Fetch single item details
   - Switch to "detail" view
   - Show back button

5. **User clicks back**
   - Return to list view
   - Show same page they were on

## State Variables

All in `App.tsx`:
```typescript
items: Item[]           // Current items on page
selectedItem?: Item     // Currently viewed item (detail page)
categories: Category[]  // All categories
loading: boolean       // Is fetching?
error?: string         // Error message if any
page: number           // Current page (0-indexed)
search: string         // Search query
selectedCategory?: number  // Selected category filter
showDetail: boolean    // Show detail page or list?
```

## Debug Tips

**See API responses:**
- Open DevTools → Network tab
- Make a request, click on it, see Response

**Check component state:**
- Install React DevTools browser extension
- Inspect element, see state values

**API not working:**
- Verify backend running: `curl http://localhost:8080/api/categories/list`
- Check browser console for errors
- Check DevTools Network tab for request/response

**Changes not showing:**
- File saved → Vite reloads automatically
- If not, clear cache (Ctrl+Shift+Delete)
- Hard refresh (Ctrl+F5)

**Items not appearing:**
- Check API endpoint in browser DevTools Network tab
- Make sure backend running
- Verify data returned from API looks right

## Page Flow

```
[Categories Load]
      ↓
[Show Item List] ← User searches/filters
      ↓
[User clicks item]
      ↓
[Show Item Detail]
      ↓
[User clicks back] → Return to list
```
