# Authentication & User Management System

A complete authentication and user management system built with **React** (Frontend) and **Spring Boot** (Backend), featuring secure user registration, login, password recovery, email verification, and administrative user management.

## 🚀 Features

### 🔐 Authentication System
- **User Registration** with email verification
- **Secure Login** with JWT token authentication
- **Password Recovery** (Forgot Password / Reset Password)
- **Email Verification** for account activation
- **JWT Token Management** with refresh tokens
- **Role-based Access Control** (User/Admin roles)

### 👥 User Management (Admin)
- **View All Users** - Admin dashboard to see all registered users
- **Update User Information** - Edit user profiles and roles
- **Delete Users** - Remove users from the system
- **User Profile Management** - Users can view and update their own profiles

### 📧 Email Services
- **Account Verification Emails** - Automated email verification on registration
- **Password Reset Emails** - Secure password reset links via email
- **Account Activity Notifications** - Email alerts for account changes

## 🛠️ Technology Stack

### Frontend
- **React.js** - User interface framework
- **React Router** - Client-side routing
- **Axios** - HTTP client for API calls
- **CSS3** - Styling and responsive design
- **Context API** - State management for authentication

### Backend
- **Spring Boot** - Java backend framework
- **Spring Security** - Authentication and authorization
- **JWT (JSON Web Tokens)** - Secure authentication tokens
- **Spring Data JPA** - Database operations
- **MySQL** - Database
- **JavaMail** - Email service integration
- **FreeMarker** - Email template engine

## 📁 Project Structure

```
├── FE/frontend/                          # React Frontend
│   └── src/
│       ├── Pages/
│       │   ├── Login.jsx                 # User login page
│       │   ├── Register.jsx              # User registration page
│       │   ├── ForgotPassword.jsx        # Forgot password form
│       │   ├── ResetPassword.jsx         # Reset password form
│       │   ├── UserProfile.jsx           # User profile page
│       │   └── userspage/
│       │       ├── UserManagementPage.jsx   # Admin user management
│       │       ├── UpdateUser.jsx           # Edit user form
│       │       └── ProfilePage.jsx          # User profile view
│       ├── context/
│       │   └── AuthContext.jsx           # Authentication context
│       ├── services/
│       │   ├── userService.js            # User API service
│       │   └── api.js                    # HTTP client configuration
│       └── Components/
│           ├── ProtectedRoute.jsx        # Route protection
│           ├── AdminRoute.jsx            # Admin-only routes
│           ├── UserDetailsModal.jsx      # User details popup
│           └── UserForm.jsx              # User form component
│
└── SpareParts/                           # Spring Boot Backend
    └── src/main/
        ├── java/com/AutoService/SpareParts/
        │   ├── Controller/
        │   │   ├── AuthController.java          # Authentication endpoints
        │   │   └── UserManagementController.java # User management endpoints
        │   ├── Service/
        │   │   ├── UserService.java             # User business logic
        │   │   ├── AuthService.java             # Authentication logic
        │   │   ├── MailService.java             # Email service
        │   │   ├── EmailVerificationTokenService.java
        │   │   ├── PasswordResetTokenService.java
        │   │   └── RefreshTokenService.java
        │   ├── Model/
        │   │   ├── User.java                    # User entity
        │   │   ├── Role.java                    # Role entity
        │   │   ├── Token/                       # Token models
        │   │   └── Mail.java                    # Email model
        │   ├── Repository/
        │   │   ├── UserRepository.java          # User data access
        │   │   ├── RoleRepository.java          # Role data access
        │   │   └── *TokenRepository.java        # Token repositories
        │   ├── Security/                        # Security configuration
        │   ├── Exception/                       # Custom exceptions
        │   ├── Event/                          # Application events
        │   └── Config/                         # Configuration classes
        └── resources/
            ├── templates/                       # Email templates
            │   ├── email-verification.ftl      # Verification email
            │   └── reset-link.ftl              # Password reset email
            ├── application.properties           # App configuration
            └── mail.properties                 # Email configuration
```

## 🔧 Setup & Installation

### Prerequisites
- **Node.js** (v14 or higher)
- **Java 11** or higher
- **MySQL** database
- **Maven** (for building Spring Boot app)

### Backend Setup

1. **Configure Database**
   ```properties
   # Update application.properties
   spring.datasource.url=jdbc:mysql://localhost:3306/login_db?createDatabaseIfNotExist=true
   spring.datasource.username=root
   spring.datasource.password=yourpassword
   ```

2. **Configure Email Service**
   ```properties
   # Update mail.properties
   spring.mail.host=smtp.gmail.com
   spring.mail.port=587
   spring.mail.username=your-email@gmail.com
   spring.mail.password=your-app-password
   ```

3. **Build and Run Backend**
   ```bash
   cd SpareParts
   mvn clean install
   mvn spring-boot:run
   ```
   Backend will start on `http://localhost:8080`

### Frontend Setup

1. **Install Dependencies**
   ```bash
   cd FE/frontend
   npm install
   ```

2. **Configure API Base URL**
   ```javascript
   // Update src/services/api.js
   const API_BASE_URL = 'http://localhost:8080';
   ```

3. **Start Frontend**
   ```bash
   npm start
   ```
   Frontend will start on `http://localhost:3000`

## 🔗 API Endpoints

### Authentication Endpoints
```
POST /api/auth/signup              # User registration
POST /api/auth/signin              # User login
POST /api/auth/signout             # User logout
POST /api/auth/password/forgot     # Request password reset
POST /api/auth/password/reset      # Reset password
GET  /api/auth/verify/email        # Verify email address
POST /api/auth/token/refresh       # Refresh JWT token
```

### User Management Endpoints
```
GET    /api/users                  # Get all users (Admin)
GET    /api/users/{id}             # Get user by ID
PUT    /api/users/{id}             # Update user
DELETE /api/users/{id}             # Delete user (Admin)
GET    /api/users/me               # Get current user profile
PUT    /api/users/me               # Update current user profile
```

## 🔐 Authentication Flow

### Registration Process
1. User fills registration form
2. Backend creates unverified user account
3. Email verification link sent to user's email
4. User clicks verification link
5. Account becomes active and verified

### Login Process
1. User provides email and password
2. Backend validates credentials
3. JWT access token and refresh token generated
4. Frontend stores tokens and user data
5. Protected routes become accessible

### Password Reset Process
1. User requests password reset with email
2. Backend generates secure reset token
3. Reset link sent to user's email
4. User clicks link and provides new password
5. Password updated and user can login

## 👨‍💼 User Roles

### Regular User
- Register and login to their account
- View and update their profile
- Reset password via email
- Verify email address

### Admin User
- All regular user permissions
- View list of all users
- Update any user's information
- Delete users from system
- Access user management dashboard

## 🔒 Security Features

- **Password Encryption** using BCrypt
- **JWT Token Authentication** for stateless security
- **Token Expiration** and automatic refresh
- **Email Verification** required for account activation
- **Secure Password Reset** with time-limited tokens
- **Role-based Access Control** for admin functions
- **CORS Configuration** for cross-origin requests
- **Input Validation** and sanitization

## 📧 Email Templates

### Email Verification
- Professional HTML template
- Branded confirmation button
- Secure verification link
- User-friendly instructions

### Password Reset
- Clear reset instructions
- Secure reset button/link
- Time-limited validity notice
- Security reminders

## 🚀 Usage Examples

### User Registration
```javascript
// Frontend - Register new user
const registerUser = async (userData) => {
  try {
    const response = await userService.register(userData);
    // Check email for verification link
  } catch (error) {
    // Handle registration errors
  }
};
```

### User Login
```javascript
// Frontend - Login user
const loginUser = async (credentials) => {
  try {
    const response = await userService.login(credentials);
    // Store JWT token and redirect
  } catch (error) {
    // Handle login errors
  }
};
```

### Admin User Management
```javascript
// Frontend - Get all users (Admin only)
const getAllUsers = async () => {
  try {
    const users = await userService.getAllUsers();
    // Display users in management interface
  } catch (error) {
    // Handle authorization errors
  }
};
```

## 🔄 Development Workflow

1. **Start Backend**: Run Spring Boot application
2. **Start Frontend**: Run React development server
3. **Test Authentication**: Register → Verify Email → Login
4. **Test User Management**: Login as admin → Manage users
5. **Test Password Reset**: Forgot password → Check email → Reset

## 🐛 Troubleshooting

### Common Issues

**Email Not Sending**
- Check SMTP configuration in `mail.properties`
- Verify email credentials and app passwords
- Check firewall/network restrictions

**Database Connection**
- Ensure MySQL is running
- Verify database credentials
- Check if database exists or auto-creation is enabled

**JWT Token Issues**
- Check token expiration settings
- Verify JWT secret key configuration
- Ensure refresh token mechanism is working

**CORS Errors**
- Update CORS configuration in WebConfig
- Check API base URL in frontend
- Verify allowed origins and methods

## 🔮 Future Enhancements

- **Two-Factor Authentication (2FA)**
- **Social Media Login** (Google, Facebook, GitHub)
- **Account Lockout** after failed login attempts
- **Password Strength Validation**
- **User Activity Logging**
- **Bulk User Operations**
- **Advanced User Filtering**
- **User Profile Pictures**
- **Account Deactivation** (vs deletion)

## 📝 License

This project is licensed under the MIT License - see the LICENSE file for details.

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Commit your changes
4. Push to the branch
5. Create a Pull Request

## 📞 Support

For support or questions, please contact the development team or create an issue in the repository.