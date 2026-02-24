# LIMS Frontend - Testing Guide

## Manual Testing Checklist

### Prerequisites
- Backend API running on http://localhost:8000
- Frontend running on http://localhost:3000
- Database initialized with test users

## 1. Authentication Testing

### Login Page Tests
- [ ] Navigate to http://localhost:3000
- [ ] Verify redirect to /login if not authenticated
- [ ] Test with empty credentials (should show validation)
- [ ] Test with wrong credentials (should show error)
- [ ] Test with admin credentials (admin/admin123)
- [ ] Verify redirect to /dashboard on success
- [ ] Verify token stored in localStorage
- [ ] Verify user data stored in localStorage

### Logout Tests
- [ ] Click logout button
- [ ] Verify redirect to /login
- [ ] Verify token removed from localStorage
- [ ] Verify user data removed from localStorage
- [ ] Try accessing protected route (should redirect to login)

### Token Expiration Tests
- [ ] Login successfully
- [ ] Wait for token to expire (or manually set expired token)
- [ ] Make API request
- [ ] Verify auto-logout and redirect to login

## 2. Role-Based Access Testing

### Admin Role Tests
Login as admin (admin/admin123):
- [ ] Can access /dashboard
- [ ] Can access /patients
- [ ] Can access /samples
- [ ] Can access /tests
- [ ] Can access /reports
- [ ] Can access /users (admin only page)
- [ ] Can approve reports
- [ ] Can create/edit/delete users

### Lab Tech Role Tests
Login as labtech (labtech/labtech123):
- [ ] Can access /dashboard
- [ ] Can access /patients
- [ ] Can access /samples
- [ ] Can access /tests
- [ ] Can access /reports
- [ ] Cannot access /users (should not see in menu)
- [ ] Can approve reports
- [ ] Cannot access /users directly (type URL)

### Receptionist Role Tests
Login as reception (reception/reception123):
- [ ] Can access /dashboard
- [ ] Can access /patients
- [ ] Can access /samples
- [ ] Can access /tests
- [ ] Can access /reports
- [ ] Cannot access /users
- [ ] Cannot approve reports (button not visible)

## 3. Dashboard Testing

- [ ] View shows correct statistics
- [ ] All stat cards display numbers
- [ ] User information shows current user
- [ ] Quick links navigate correctly
- [ ] Role-specific links display correctly

## 4. Patient Management Testing

### Patient List
- [ ] Table displays all patients
- [ ] Columns show correct data
- [ ] Empty state shows when no patients
- [ ] Scrolling works on small screens

### Create Patient
- [ ] Click "Add Patient" button
- [ ] Modal opens
- [ ] Form fields are empty
- [ ] Test required field validation:
  - [ ] First name required
  - [ ] Last name required
  - [ ] Date of birth required
  - [ ] Gender required
- [ ] Test optional fields work
- [ ] Test email validation
- [ ] Test phone validation
- [ ] Submit form with valid data
- [ ] Modal closes
- [ ] Table refreshes with new patient
- [ ] New patient appears in list

### Edit Patient
- [ ] Click "Edit" on a patient
- [ ] Modal opens with pre-filled data
- [ ] Modify fields
- [ ] Submit changes
- [ ] Verify changes in table
- [ ] Test validation still works

### Delete Patient
- [ ] Click "Delete" on a patient
- [ ] Confirmation dialog appears
- [ ] Click "Cancel" - nothing happens
- [ ] Click "Delete" again
- [ ] Confirm deletion
- [ ] Patient removed from list

## 5. Sample Management Testing

### Sample List
- [ ] Table displays all samples
- [ ] Patient names display correctly
- [ ] Sample types show correctly
- [ ] Status badges display with correct colors
- [ ] Collection dates formatted correctly

### Create Sample
- [ ] Click "Add Sample"
- [ ] Form validation works:
  - [ ] Patient selection required
  - [ ] Sample type required
  - [ ] Collection date required
  - [ ] Status required
- [ ] Patient dropdown shows all patients
- [ ] Sample type dropdown has options
- [ ] Status dropdown has options
- [ ] Notes field is optional
- [ ] Submit creates sample
- [ ] Sample appears in list

### Edit Sample
- [ ] Click "Edit" on a sample
- [ ] Form pre-fills correctly
- [ ] Can change patient
- [ ] Can change status
- [ ] Submit updates sample

### Delete Sample
- [ ] Click "Delete" with confirmation
- [ ] Sample removed from list

## 6. Test Management Testing

### Test List
- [ ] Table displays all tests
- [ ] Sample info displays correctly
- [ ] Patient name shows for sample
- [ ] Test names display
- [ ] Status badges show correctly
- [ ] Results display or show "-"

### Create Test
- [ ] Click "Add Test"
- [ ] Sample dropdown shows samples with patient info
- [ ] Test name dropdown has medical tests
- [ ] Test date defaults to today
- [ ] Status dropdown works
- [ ] Result textarea optional
- [ ] Notes field optional
- [ ] Submit creates test
- [ ] Test appears in list

### Edit Test
- [ ] Can change status from pending to in_progress
- [ ] Can add results
- [ ] Can mark as completed
- [ ] Changes save correctly

### Test Status Workflow
- [ ] Create test with "pending" status
- [ ] Edit to "in_progress"
- [ ] Add results
- [ ] Change to "completed"
- [ ] Verify status changes in table

## 7. Report Management Testing

### Report List
- [ ] Table displays all reports
- [ ] Patient names display
- [ ] Test names display
- [ ] Generated dates formatted
- [ ] Status badges display

### Create Report
- [ ] Click "Create Report"
- [ ] Patient dropdown shows patients
- [ ] Test dropdown shows only completed tests
- [ ] Content textarea required
- [ ] Status dropdown works
- [ ] Submit creates report
- [ ] Report appears in list

### View Report
- [ ] Click "View" on a report
- [ ] Modal shows report details
- [ ] All fields display correctly
- [ ] Content formatted properly
- [ ] Close button works

### Approve Report (Lab Tech/Admin only)
- [ ] Login as lab tech or admin
- [ ] Find pending report
- [ ] "Approve" button visible
- [ ] Click "Approve"
- [ ] Confirmation dialog appears
- [ ] Confirm approval
- [ ] Status changes to "approved"
- [ ] Approve button disappears

### Approve Report (Receptionist - should not work)
- [ ] Login as receptionist
- [ ] View reports
- [ ] Approve button NOT visible
- [ ] Cannot approve reports

### Delete Report
- [ ] Click "Delete" with confirmation
- [ ] Report removed from list

## 8. User Management Testing (Admin Only)

### Access Control
- [ ] Login as admin - can access /users
- [ ] Login as lab tech - cannot see Users menu
- [ ] Login as receptionist - cannot see Users menu
- [ ] Try accessing /users as non-admin (should show access denied)

### User List
- [ ] Table displays all users
- [ ] Username, full name, email display
- [ ] Roles formatted correctly
- [ ] Status badges show active/inactive
- [ ] Created dates formatted

### Create User
- [ ] Click "Add User"
- [ ] Test validation:
  - [ ] Username required (min 3 chars)
  - [ ] Full name required
  - [ ] Password required (min 6 chars)
  - [ ] Role required
- [ ] Email validation works
- [ ] Role dropdown has all roles
- [ ] Active checkbox works
- [ ] Submit creates user
- [ ] User appears in list

### Edit User
- [ ] Click "Edit" on a user
- [ ] Username disabled (cannot change)
- [ ] Can change full name
- [ ] Can change email
- [ ] Can change role
- [ ] Can change active status
- [ ] Password field shows placeholder
- [ ] Leave password empty (keeps current)
- [ ] Or enter new password (updates it)
- [ ] Submit updates user

### Delete User
- [ ] Click "Delete" with confirmation
- [ ] User removed from list

### Test New User Login
- [ ] Create new user via UI
- [ ] Logout
- [ ] Login with new credentials
- [ ] Verify access based on role

## 9. Responsive Design Testing

### Desktop (1400px+)
- [ ] All elements visible
- [ ] Tables not cramped
- [ ] Forms well-spaced
- [ ] Navigation horizontal

### Tablet (768px - 1400px)
- [ ] Layout adjusts appropriately
- [ ] Tables may scroll horizontally
- [ ] Forms stack properly

### Mobile (<768px)
- [ ] Hamburger menu appears
- [ ] Menu opens on click
- [ ] All pages accessible
- [ ] Tables scroll horizontally
- [ ] Forms stack vertically
- [ ] Buttons full width
- [ ] Touch targets adequate
- [ ] Modal fits screen

## 10. Error Handling Testing

### Network Errors
- [ ] Stop backend server
- [ ] Try to login (should show connection error)
- [ ] Try to load patients (should show error)
- [ ] Error messages are user-friendly

### API Errors
- [ ] Try to create invalid data
- [ ] Backend validation errors display
- [ ] Try to access non-existent resource
- [ ] 404 errors handled gracefully

### Form Errors
- [ ] Submit empty forms
- [ ] Validation errors display
- [ ] Error messages clear and helpful
- [ ] Errors clear on correction

## 11. Navigation Testing

### Menu Navigation
- [ ] Click Dashboard link
- [ ] Click Patients link
- [ ] Click Samples link
- [ ] Click Tests link
- [ ] Click Reports link
- [ ] Click Users link (if admin)
- [ ] All links navigate correctly
- [ ] Active link highlighted

### Browser Navigation
- [ ] Use browser back button
- [ ] Use browser forward button
- [ ] Bookmark a page URL
- [ ] Open bookmarked URL
- [ ] Refresh page (stays on same page)

### Direct URL Access
- [ ] Type /dashboard in URL
- [ ] Type /patients in URL
- [ ] Type /users as non-admin (access denied)
- [ ] Type invalid URL (redirects to /)

## 12. Data Integrity Testing

### Data Relationships
- [ ] Create patient
- [ ] Create sample for that patient
- [ ] Create test for that sample
- [ ] Create report for that test
- [ ] Verify all data links correctly
- [ ] Delete test (if allowed)
- [ ] Delete sample (if allowed)
- [ ] Delete patient (if allowed)
- [ ] Check for orphaned records

### Data Consistency
- [ ] Edit patient name
- [ ] Verify name updates in sample list
- [ ] Edit sample info
- [ ] Verify info updates in test list

## 13. Performance Testing

### Loading States
- [ ] All pages show loading spinner
- [ ] Loading disappears when data loads
- [ ] No flash of empty content

### Large Datasets
- [ ] Add 50+ patients
- [ ] Table scrolls smoothly
- [ ] No lag in rendering
- [ ] Search/filter works quickly

### Modal Performance
- [ ] Open/close modal multiple times
- [ ] No memory leaks
- [ ] Forms reset properly

## 14. Security Testing

### XSS Prevention
- [ ] Try entering `<script>alert('XSS')</script>` in text fields
- [ ] Verify script does not execute
- [ ] HTML escaped in display

### SQL Injection
- [ ] Try SQL injection in text fields
- [ ] Backend should handle safely
- [ ] No error messages leak info

### Authentication Bypass
- [ ] Try accessing protected routes without login
- [ ] Try manipulating localStorage token
- [ ] Try expired token
- [ ] All should redirect to login

### Authorization Bypass
- [ ] Try accessing /users as non-admin via URL
- [ ] Try calling admin API as non-admin
- [ ] All should be blocked

## 15. Browser Compatibility Testing

Test in multiple browsers:
- [ ] Chrome (latest)
- [ ] Firefox (latest)
- [ ] Safari (latest)
- [ ] Edge (latest)
- [ ] Mobile Safari (iOS)
- [ ] Chrome Mobile (Android)

## 16. Accessibility Testing

### Keyboard Navigation
- [ ] Tab through form fields
- [ ] Submit form with Enter key
- [ ] Close modal with Escape
- [ ] Navigate menu with Tab

### Screen Reader (if available)
- [ ] Forms have labels
- [ ] Buttons have descriptive text
- [ ] Errors announced

### Color Contrast
- [ ] Text readable on backgrounds
- [ ] Status badges have good contrast
- [ ] Links distinguishable

## Test Reporting Template

```
Date: ___________
Tester: ___________
Browser: ___________
OS: ___________

Test Results:
- Passed: ____ / ____
- Failed: ____ / ____
- Blocked: ____ / ____

Critical Issues:
1.
2.

Minor Issues:
1.
2.

Notes:

```

## Automated Testing (Future)

### Unit Tests (Jest + React Testing Library)
```bash
npm test
```

### E2E Tests (Cypress/Playwright)
```bash
npm run test:e2e
```

### Test Coverage
```bash
npm run test:coverage
```

## Bug Reporting Format

When reporting bugs, include:
1. **Title:** Brief description
2. **Steps to Reproduce:**
   - Step 1
   - Step 2
   - Step 3
3. **Expected Result:** What should happen
4. **Actual Result:** What actually happened
5. **Screenshots:** If applicable
6. **Browser/OS:** Browser and OS versions
7. **Console Errors:** Any JavaScript errors
8. **Severity:** Critical/High/Medium/Low

## Test Data

### Test Patients
- John Doe, Male, 1980-01-15
- Jane Smith, Female, 1990-05-20
- Bob Johnson, Male, 1975-10-10

### Test Samples
- Blood sample from John Doe
- Urine sample from Jane Smith
- Tissue sample from Bob Johnson

### Test Tests
- CBC for John Doe's blood sample
- Urinalysis for Jane Smith's urine sample
- Biopsy for Bob Johnson's tissue sample

### Test Users
- admin / admin123 (Admin)
- labtech / labtech123 (Lab Tech)
- reception / reception123 (Receptionist)

---

For development setup, see [README.md](./README.md)
For quick start, see [QUICKSTART.md](./QUICKSTART.md)
