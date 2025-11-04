# Admin Frontend - Dashboard (React)

React dashboard at http://localhost:3001. Login: `admin` / `admin123`.

Tech: React 19 + TypeScript + Material-UI. Calls backend API at http://localhost:8080.

## Quick Start

```bash
# Docker (from project root)
docker-compose up -d
# Admin at http://localhost:3001

# Local development
cd admin-frontend
npm install
npm run dev
# Admin at http://localhost:3001
```

## File Structure

```
src/
├── App.tsx              ← Main router, page layout
├── AuthContext.tsx      ← Login/logout, current user
├── pages/
│   ├── Login.tsx        ← Login form
│   ├── Dashboard.tsx    ← Home page, stats
│   ├── Items.tsx        ← Item list
│   ├── ItemEdit.tsx     ← Create/edit item form
│   ├── ItemDetail.tsx   ← View one item
│   ├── Categories.tsx   ← Category list
│   ├── CategoryEdit.tsx ← Create/edit category
│   ├── [Users pages]    ← Same pattern for users
└── App.css              ← All styles
```

## What to Edit for Common Tasks

### Change Login UI / Add Field to Login Form
Edit: `pages/Login.tsx`
- Form fields defined here
- API call to `/api/auth/login`
- Styling inline

### Change Dashboard Stats / Add New Stat Card
Edit: `pages/Dashboard.tsx`
- Fetch data from API
- Display stats cards using Material-UI
- Example: Add "total revenue" stat

### Create New Page (e.g., Reports)
1. Create `pages/Reports.tsx`
2. Add route in `App.tsx`:
```typescript
<Route path="/reports" element={<Reports />} />
```
3. Add link in sidebar navigation

### Change Design / Colors / Styling
Edit: `App.css` or use inline `sx={{}}` in Material-UI components

### Add New Form Field to Item Create Form
Edit: `pages/ItemEdit.tsx`
1. Add input field to form
2. Update state variable to include new field
3. Add field to POST/PUT API request

### Check if User is Logged In
In any component:
```typescript
import { useAuth } from '../AuthContext';

function MyComponent() {
    const { user, isLoading } = useAuth();

    if (!user) {
        // Not logged in
    }

    if (user.userType === 'ADMIN') {
        // User is admin
    }
}
```

### Conditionally Show/Hide Delete Button Based on User Role
Already implemented in list pages. Example from `pages/Items.tsx`:
```typescript
{user?.userType === 'ADMIN' && (
    <button onClick={() => handleDelete(item.itemId)}>Delete</button>
)}
```

### Call API from Component
```typescript
// Basic GET
const response = await fetch(`http://localhost:8080/api/items`);
const data = await response.json();

// POST with user type header
const response = await fetch(`http://localhost:8080/api/items`, {
    method: 'POST',
    headers: {
        'Content-Type': 'application/json',
        'X-User-Type': user.userType  // ADMIN or EDITOR
    },
    body: JSON.stringify(formData)
});

// DELETE (requires ADMIN)
const response = await fetch(`http://localhost:8080/api/items/1`, {
    method: 'DELETE',
    headers: {
        'X-User-Type': user.userType
    }
});
```

### Change API Base URL
Edit: `.env` file in admin-frontend root
```
VITE_API_BASE_URL=http://localhost:8080
```

Or set in `docker-compose.yml` environment variables

## Special Files

### `vite.config.ts`
Build tool config. Usually don't touch.

### `eslint.config.js`
Code quality rules. Change if you want different linting.

### `tsconfig.json`
TypeScript config. Usually don't touch.

### `package.json`
List of dependencies (npm libraries).
- Includes React, TypeScript, Material-UI, etc.
- If you need new library: `npm install library-name`
- Then `npm run build` to rebuild

## Routing & Protected Pages

Current structure in `App.tsx`:
- Public: Login page
- Protected: All dashboard pages (redirect to login if not authenticated)

To add new protected page:
```typescript
<Route path="/new-page" element={<ProtectedRoute><NewPage /></ProtectedRoute>} />
```

## How Data Flows

1. Component loads → calls API
2. API returns data → stored in React state
3. User changes form → state updates
4. User saves → POST/PUT to API
5. API returns success/error → show message
6. Reload data from API

Example from Items list:
```typescript
// Load items on page load
useEffect(() => {
    fetch(`http://localhost:8080/api/items?page=${page}&size=10`)
        .then(r => r.json())
        .then(data => setItems(data.data.content))
}, [page]);  // Reload when page changes

// User clicks delete
const handleDelete = async (id) => {
    const response = await fetch(`http://localhost:8080/api/items/${id}`, {
        method: 'DELETE',
        headers: { 'X-User-Type': user.userType }
    });
    if (response.ok) {
        setItems(items.filter(i => i.itemId !== id));  // Remove from list
    }
};
```

## Common Changes

**Add new filter to Items list:**
- Add state variable: `const [search, setSearch] = useState('')`
- Add filter to API call: `...&search=${search}`
- Add input field in JSX

**Add field to Item form:**
- Add to state: `const [formData, setFormData] = useState({ ...existing, newField: '' })`
- Add input: `<input value={formData.newField} onChange={...} />`
- Include in POST body

**Change table columns in Item list:**
- Edit `pages/Items.tsx`
- Add/remove `<th>` and `<td>` elements
- Or if using Material-UI Table: add/remove TableCell components

**Add new API call:**
- Write fetch() call with correct URL, method, headers
- Handle response (success/error)
- Update state to show result

## Debug Tips

**See API responses:**
- Open browser DevTools → Network tab
- Make request, click on it, see Response

**Check current user:**
- Open DevTools → Console
- Type: `localStorage.getItem('user')`
- Shows logged-in user info

**See React state:**
- Install React DevTools browser extension
- Inspect component, see state in DevTools

**API not responding:**
- Verify backend running: `curl http://localhost:8080/swagger-ui/`
- Check browser Network tab for 404/500 errors
- Check backend logs: `docker-compose logs backend`

**Changes not showing:**
- Save file → Vite reloads automatically
- If not, clear browser cache (Ctrl+Shift+Delete)
- Hard refresh (Ctrl+F5)

## Environment Variables

`.env` file in admin-frontend:
```
VITE_API_BASE_URL=http://localhost:8080
```

Used in code as:
```typescript
const apiUrl = import.meta.env.VITE_API_BASE_URL;
```

## Page Roles

| Page | Who Can View | Who Can Delete |
|------|--------------|--------|
| Login | Everyone | N/A |
| Dashboard | ADMIN + EDITOR | N/A |
| Items, Categories, Users | ADMIN + EDITOR | ADMIN only |

Frontend hides delete buttons for EDITOR.
Backend rejects DELETE from EDITOR anyway (double protection).
