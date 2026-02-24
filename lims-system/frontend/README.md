# LIMS Frontend

A comprehensive React-based frontend application for the Laboratory Information Management System (LIMS).

## Features

- **Authentication & Authorization**
  - JWT-based authentication
  - Role-based access control (Admin, Lab Tech, Receptionist)
  - Protected routes
  - Token storage in localStorage
  - Auto-logout on token expiration

- **Patient Management**
  - Create, read, update, delete patients
  - Patient details with demographics
  - Form validation

- **Sample Management**
  - Track samples with different types (Blood, Urine, etc.)
  - Link samples to patients
  - Status tracking (Collected, Received, Processing, Analyzed)

- **Test Management**
  - Manage various test types
  - Link tests to samples
  - Track test status and results
  - Multiple test categories (CBC, Lipid Panel, etc.)

- **Report Management**
  - Generate reports from completed tests
  - View detailed report content
  - Approve reports (Lab Tech and Admin only)
  - Status tracking

- **User Management** (Admin only)
  - Create and manage user accounts
  - Assign roles
  - Activate/deactivate users

- **Dashboard**
  - System statistics
  - Quick navigation
  - User information

## Tech Stack

- **React** 18.2.0 - UI framework
- **React Router** 6.20.0 - Navigation and routing
- **Axios** 1.6.2 - HTTP client
- **jwt-decode** 4.0.0 - JWT token parsing
- **React Scripts** 5.0.1 - Build tools

## Project Structure

```
frontend/
├── public/
│   └── index.html          # HTML template
├── src/
│   ├── components/         # Reusable components
│   │   ├── Layout.js       # Main layout wrapper
│   │   ├── Navbar.js       # Navigation bar
│   │   ├── ProtectedRoute.js  # Route protection
│   │   └── LoadingSpinner.js  # Loading indicator
│   ├── pages/              # Page components
│   │   ├── LoginPage.js    # Login page
│   │   ├── DashboardPage.js   # Dashboard
│   │   ├── PatientsPage.js    # Patient management
│   │   ├── SamplesPage.js     # Sample management
│   │   ├── TestsPage.js       # Test management
│   │   ├── ReportsPage.js     # Report viewing
│   │   └── UsersPage.js       # User management
│   ├── services/           # API and auth services
│   │   ├── api.js          # API client and endpoints
│   │   └── authService.js  # Authentication service
│   ├── utils/              # Utility functions
│   │   └── helpers.js      # Helper functions
│   ├── App.js              # Main app component
│   ├── App.css             # Global styles
│   ├── index.js            # Entry point
│   └── index.css           # Base styles
├── .env                    # Environment variables
├── .gitignore              # Git ignore rules
├── package.json            # Dependencies
└── README.md               # This file
```

## Installation

### Prerequisites

- Node.js (v14 or higher)
- npm or yarn
- Backend API running on port 8000

### Steps

1. **Navigate to the frontend directory:**
   ```bash
   cd lims-system/frontend
   ```

2. **Install dependencies:**
   ```bash
   npm install
   ```

3. **Configure environment variables:**

   The `.env` file is already configured with default values:
   ```
   REACT_APP_API_URL=http://localhost:8000/api
   REACT_APP_NAME=LIMS System
   ```

   Modify if your backend runs on a different URL.

4. **Start the development server:**
   ```bash
   npm start
   ```

   The application will open at `http://localhost:3000`

## Available Scripts

### `npm start`
Runs the app in development mode at `http://localhost:3000`

### `npm run build`
Builds the app for production to the `build` folder

### `npm test`
Launches the test runner

### `npm run eject`
Ejects from Create React App (one-way operation)

## Usage

### Login Credentials

Use these default credentials to log in:

- **Admin:**
  - Username: `admin`
  - Password: `admin123`

- **Lab Tech:**
  - Username: `labtech`
  - Password: `labtech123`

- **Receptionist:**
  - Username: `reception`
  - Password: `reception123`

### Role Permissions

| Feature | Admin | Lab Tech | Receptionist |
|---------|-------|----------|--------------|
| Dashboard | ✓ | ✓ | ✓ |
| View Patients | ✓ | ✓ | ✓ |
| Manage Patients | ✓ | ✓ | ✓ |
| View Samples | ✓ | ✓ | ✓ |
| Manage Samples | ✓ | ✓ | ✓ |
| View Tests | ✓ | ✓ | ✓ |
| Manage Tests | ✓ | ✓ | ✓ |
| View Reports | ✓ | ✓ | ✓ |
| Approve Reports | ✓ | ✓ | ✗ |
| Manage Users | ✓ | ✗ | ✗ |

## API Configuration

The frontend communicates with the backend API using Axios. The API client is configured in `src/services/api.js` with:

- Automatic JWT token injection
- Request/response interceptors
- Error handling
- 401 auto-logout

### API Endpoints

All endpoints are prefixed with `/api`:

- **Auth:** `/auth/token`, `/users/me`
- **Patients:** `/patients/`
- **Samples:** `/samples/`
- **Tests:** `/tests/`
- **Reports:** `/reports/`
- **Users:** `/users/`
- **Stats:** `/stats/dashboard`

## Authentication Flow

1. User enters credentials on login page
2. Frontend sends POST request to `/api/auth/token`
3. Backend returns JWT access token
4. Token stored in localStorage
5. Token automatically added to all subsequent requests
6. Token validated on protected routes
7. Auto-logout on token expiration

## Security Features

- JWT token validation
- Role-based access control
- Protected routes
- Automatic token expiration handling
- XSS protection through React
- Input validation and sanitization

## Responsive Design

The application is fully responsive and works on:
- Desktop (1400px+)
- Tablet (768px - 1400px)
- Mobile (< 768px)

Key responsive features:
- Hamburger menu on mobile
- Stacked forms on smaller screens
- Scrollable tables
- Touch-friendly buttons

## Customization

### Styling

The app uses vanilla CSS with a clean, professional design. Modify these files:

- `src/App.css` - Global styles, utilities, components
- `src/index.css` - Base styles
- Component-specific CSS files

### Color Scheme

Primary colors:
- Primary Blue: `#007bff`
- Secondary Gray: `#6c757d`
- Success Green: `#28a745`
- Danger Red: `#dc3545`
- Background: `#f5f5f5`

### Adding New Pages

1. Create page component in `src/pages/`
2. Add route in `src/App.js`
3. Add navigation link in `src/components/Navbar.js`
4. Add API endpoints in `src/services/api.js`

## Troubleshooting

### Cannot connect to backend
- Verify backend is running on port 8000
- Check `REACT_APP_API_URL` in `.env`
- Check browser console for CORS errors

### Login fails
- Verify credentials are correct
- Check backend database has users
- Check browser network tab for error details

### Token expired errors
- Token expires based on backend configuration
- Log out and log back in
- Check backend JWT expiration settings

### Port 3000 already in use
```bash
# Kill the process
lsof -ti:3000 | xargs kill -9
# Or use a different port
PORT=3001 npm start
```

## Production Deployment

### Build for production
```bash
npm run build
```

This creates an optimized production build in the `build/` folder.

### Environment Variables

For production, update `.env` or create `.env.production`:
```
REACT_APP_API_URL=https://your-api-domain.com/api
REACT_APP_NAME=LIMS System
```

### Deployment Options

1. **Static Hosting (Netlify, Vercel, GitHub Pages)**
   - Upload `build/` folder
   - Configure redirects for React Router

2. **Docker**
   ```dockerfile
   FROM node:18-alpine
   WORKDIR /app
   COPY package*.json ./
   RUN npm install
   COPY . .
   RUN npm run build
   FROM nginx:alpine
   COPY --from=0 /app/build /usr/share/nginx/html
   EXPOSE 80
   CMD ["nginx", "-g", "daemon off;"]
   ```

3. **Apache/Nginx**
   - Copy `build/` contents to web server
   - Configure SPA routing

## Browser Support

- Chrome (latest)
- Firefox (latest)
- Safari (latest)
- Edge (latest)

## Contributing

When contributing:
1. Follow existing code style
2. Use functional components with hooks
3. Add PropTypes for components
4. Write meaningful commit messages
5. Test on multiple screen sizes

## License

This project is part of the LIMS system. See main project license.

## Support

For issues or questions:
1. Check this README
2. Review backend API documentation
3. Check browser console for errors
4. Verify network requests in DevTools

## Future Enhancements

Potential features to add:
- [ ] Dark mode
- [ ] Export reports to PDF
- [ ] Advanced search and filtering
- [ ] Pagination for large datasets
- [ ] Real-time notifications
- [ ] Barcode scanning
- [ ] Multi-language support
- [ ] Audit logs
- [ ] Data visualization charts
- [ ] Email notifications
