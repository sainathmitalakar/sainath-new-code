# LIMS Frontend - Project Structure

## Complete File Overview

```
frontend/
├── public/
│   └── index.html                 # HTML entry point
│
├── src/
│   ├── components/                # Reusable UI components
│   │   ├── Layout.js              # Main layout wrapper with Outlet
│   │   ├── Layout.css             # Layout styles
│   │   ├── Navbar.js              # Top navigation bar with role-based menu
│   │   ├── Navbar.css             # Navbar styles (responsive)
│   │   ├── ProtectedRoute.js      # Route guard for authentication & authorization
│   │   └── LoadingSpinner.js      # Reusable loading indicator
│   │
│   ├── pages/                     # Page components
│   │   ├── LoginPage.js           # Login with JWT authentication
│   │   ├── LoginPage.css          # Login page styles
│   │   ├── DashboardPage.js       # Dashboard with statistics
│   │   ├── PatientsPage.js        # Patient CRUD operations
│   │   ├── SamplesPage.js         # Sample management
│   │   ├── TestsPage.js           # Test management
│   │   ├── ReportsPage.js         # Report viewing and approval
│   │   └── UsersPage.js           # User management (admin only)
│   │
│   ├── services/                  # Business logic and API
│   │   ├── api.js                 # Axios instance with interceptors
│   │   │                          # All API endpoint functions
│   │   │                          # - authAPI, patientAPI, sampleAPI
│   │   │                          # - testAPI, reportAPI, userAPI, statsAPI
│   │   └── authService.js         # JWT token management
│   │                              # - Token storage (localStorage)
│   │                              # - Token validation & expiration
│   │                              # - Role-based authorization
│   │
│   ├── utils/                     # Helper functions
│   │   └── helpers.js             # Utility functions
│   │                              # - Date formatting
│   │                              # - Status badge classes
│   │                              # - Error handling
│   │                              # - Validation (email, phone)
│   │                              # - String manipulation
│   │
│   ├── App.js                     # Main app component with routing
│   ├── App.css                    # Global styles and utilities
│   ├── index.js                   # React entry point
│   └── index.css                  # Base CSS reset and body styles
│
├── .env                           # Environment variables (development)
├── .env.example                   # Environment variables template
├── .gitignore                     # Git ignore rules
├── .dockerignore                  # Docker ignore rules
├── Dockerfile                     # Multi-stage Docker build
├── nginx.conf                     # Nginx configuration for production
├── package.json                   # Dependencies and scripts
├── README.md                      # Complete documentation
├── QUICKSTART.md                  # Quick start guide
├── DEPLOYMENT.md                  # Deployment guide
└── PROJECT_STRUCTURE.md           # This file
```

## Component Details

### App.js
**Purpose:** Main application router and route configuration
**Routes:**
- `/login` - Public login page
- `/` - Protected layout wrapper
  - `/dashboard` - Dashboard
  - `/patients` - Patient management
  - `/samples` - Sample management
  - `/tests` - Test management
  - `/reports` - Report management
  - `/users` - User management (admin only)

### Components

#### Layout.js
- Wraps all authenticated pages
- Renders Navbar and Outlet for nested routes
- Provides consistent page structure

#### Navbar.js
- Role-based navigation menu
- User information display
- Logout functionality
- Responsive hamburger menu for mobile

#### ProtectedRoute.js
- Checks authentication status
- Validates JWT token
- Enforces role-based access control
- Redirects unauthorized users

#### LoadingSpinner.js
- Reusable loading indicator
- Used across all pages during data fetching

### Pages

#### LoginPage.js
- Username/password form
- JWT token authentication
- Error handling
- Auto-redirect if already logged in
- Demo credentials display

#### DashboardPage.js
- System statistics (patients, samples, tests)
- User information
- Quick navigation links
- Role-specific content

#### PatientsPage.js
- Patient list table
- Create/Edit patient modal
- Form validation
- Delete confirmation
- Demographics: name, DOB, gender, contact info

#### SamplesPage.js
- Sample list table
- Create/Edit sample modal
- Link to patients
- Sample types: Blood, Urine, Stool, Tissue, Swab
- Status tracking: Collected, Received, Processing, Analyzed

#### TestsPage.js
- Test list table
- Create/Edit test modal
- Link to samples (and indirectly to patients)
- Test types: CBC, Metabolic Panel, Lipid Panel, etc.
- Status: Pending, In Progress, Completed
- Results field

#### ReportsPage.js
- Report list table
- Create report modal
- View report details modal
- Approve reports (Lab Tech/Admin only)
- Status: Pending, Approved

#### UsersPage.js (Admin Only)
- User list table
- Create/Edit user modal
- Roles: Admin, Lab Tech, Receptionist
- Activate/Deactivate users
- Password management

### Services

#### api.js
**Features:**
- Axios instance with base URL
- Request interceptor (adds JWT token)
- Response interceptor (handles 401 errors)
- Organized endpoint functions by resource

**API Endpoints:**
```javascript
authAPI.login(username, password)
authAPI.getCurrentUser()

patientAPI.getAll(skip, limit)
patientAPI.getById(id)
patientAPI.create(data)
patientAPI.update(id, data)
patientAPI.delete(id)

sampleAPI.getAll(skip, limit)
sampleAPI.getById(id)
sampleAPI.getByPatient(patientId)
sampleAPI.create(data)
sampleAPI.update(id, data)
sampleAPI.delete(id)

testAPI.getAll(skip, limit)
testAPI.getById(id)
testAPI.getBySample(sampleId)
testAPI.create(data)
testAPI.update(id, data)
testAPI.delete(id)

reportAPI.getAll(skip, limit)
reportAPI.getById(id)
reportAPI.getByPatient(patientId)
reportAPI.create(data)
reportAPI.update(id, data)
reportAPI.delete(id)
reportAPI.approve(id)

userAPI.getAll(skip, limit)
userAPI.getById(id)
userAPI.create(data)
userAPI.update(id, data)
userAPI.delete(id)

statsAPI.getDashboard()
```

#### authService.js
**Methods:**
- `getToken()` - Retrieve JWT token from localStorage
- `setToken(token)` - Store JWT token
- `removeToken()` - Clear JWT token
- `getUser()` - Get user object from localStorage
- `setUser(user)` - Store user object
- `removeUser()` - Clear user object
- `isAuthenticated()` - Check if user is authenticated and token is valid
- `getUserRole()` - Get current user's role
- `hasRole(requiredRole)` - Check if user has required role or higher
- `logout()` - Clear all auth data
- `login(token, user)` - Store auth data

**Role Hierarchy:**
- Admin (level 3) - Full access
- Lab Tech (level 2) - Can approve reports
- Receptionist (level 1) - Basic operations

### Utils

#### helpers.js
**Functions:**
- `formatDate(dateString)` - Format date to readable string
- `formatDateForInput(dateString)` - Format date for input fields (YYYY-MM-DD)
- `getStatusBadgeClass(status)` - Get CSS class for status badge
- `handleApiError(error)` - Extract error message from API error
- `isValidEmail(email)` - Validate email format
- `isValidPhone(phone)` - Validate phone format
- `capitalize(str)` - Capitalize first letter
- `formatRole(role)` - Format role name (lab_tech → Lab Tech)
- `debounce(func, wait)` - Debounce function execution
- `generateId()` - Generate random ID

### Styles

#### App.css
**Includes:**
- Container and layout utilities
- Card component styles
- Button variants (primary, secondary, success, danger)
- Form controls and inputs
- Table styles
- Badge styles
- Alert styles
- Loading spinner animation
- Modal overlay and dialog
- Responsive breakpoints

#### Component-specific CSS
- `Layout.css` - Layout structure
- `Navbar.css` - Navigation styles with responsive menu
- `LoginPage.css` - Login page styles with gradient background

## Data Flow

### Authentication Flow
1. User submits login form
2. LoginPage → authAPI.login()
3. Receive JWT token
4. authService.setToken() + authService.setUser()
5. Navigate to /dashboard
6. All subsequent requests include JWT in Authorization header

### Data Fetching Flow
1. Page component mounts
2. useEffect() triggers data fetch
3. Call API service (e.g., patientAPI.getAll())
4. Axios interceptor adds JWT token
5. Receive data
6. Update component state
7. Render table/list

### Create/Edit Flow
1. User clicks "Add" or "Edit" button
2. Open modal with form
3. User fills form
4. Validate form data
5. Submit → API call (create or update)
6. Close modal
7. Reload data
8. Update table

## Key Features

### Security
- JWT authentication
- Role-based access control
- Protected routes
- Auto-logout on token expiration
- XSS protection via React
- Input validation

### User Experience
- Loading states during API calls
- Error messages for failed operations
- Form validation with inline errors
- Confirmation dialogs for destructive actions
- Responsive design for all screen sizes
- Professional UI with consistent styling

### Code Quality
- Functional components with hooks
- Reusable components and services
- Separation of concerns
- Centralized API client
- Consistent code style
- Comprehensive error handling

## Environment Variables

### REACT_APP_API_URL
- **Purpose:** Backend API base URL
- **Default:** `http://localhost:8000/api`
- **Production:** Set to your production API URL

### REACT_APP_NAME
- **Purpose:** Application name
- **Default:** `LIMS System`
- **Usage:** Displayed in browser title and UI

## Scripts

### `npm start`
- Runs development server
- Opens http://localhost:3000
- Hot reload enabled

### `npm run build`
- Creates production build
- Minifies and optimizes
- Output to `build/` directory

### `npm test`
- Runs test suite (if configured)

### `npm run eject`
- Ejects from Create React App
- Exposes webpack configuration
- **Warning:** One-way operation

## Browser Compatibility

- Chrome (latest)
- Firefox (latest)
- Safari (latest)
- Edge (latest)
- Mobile browsers (iOS Safari, Chrome Mobile)

## Bundle Size (Approximate)

- Initial bundle: ~200KB (gzipped)
- React + React DOM: ~130KB
- React Router: ~20KB
- Axios: ~15KB
- Application code: ~35KB
- Total (with dependencies): ~200KB

## Performance

- Code splitting ready (can add lazy loading)
- Optimized production build
- Minimal dependencies
- No heavy UI libraries
- Fast initial load time

## Accessibility

- Semantic HTML
- Keyboard navigation support
- Focus management
- ARIA labels (can be enhanced)
- Color contrast compliance

## Future Enhancements

Potential additions:
- [ ] Dark mode
- [ ] Advanced search and filtering
- [ ] Pagination for large datasets
- [ ] Export to PDF/Excel
- [ ] Real-time updates with WebSockets
- [ ] Barcode scanning
- [ ] Advanced data visualization
- [ ] Audit logs
- [ ] Email notifications
- [ ] Multi-language support
- [ ] Progressive Web App (PWA) features
- [ ] Unit and integration tests
- [ ] E2E tests with Cypress/Playwright

---

For getting started, see [QUICKSTART.md](./QUICKSTART.md)
For deployment, see [DEPLOYMENT.md](./DEPLOYMENT.md)
For full documentation, see [README.md](./README.md)
