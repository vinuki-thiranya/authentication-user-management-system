"use client"

import { createContext, useState, useEffect } from "react"
import { toast } from "react-toastify"
import api from "../services/api"

export const AuthContext = createContext()

export const AuthProvider = ({ children }) => {
  const [currentUser, setCurrentUser] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState(null)

  // Initialize and check if the user is logged in when the component mounts
  useEffect(() => {
    const token = localStorage.getItem("token")
    if (token) {
      fetchCurrentUser()
    } else {
      setLoading(false)
    }
  }, [])

  // Fetch current logged-in user details
  const fetchCurrentUser = async () => {
    try {
      setLoading(true)
      const response = await api.get("/api/user/me")
      setCurrentUser(response.data)
      setError(null)
    } catch (err) {
      console.error("Failed to fetch user:", err)
      logout() // If user fetch fails, logout
    } finally {
      setLoading(false)
    }
  }

  // Handle user login
  const login = async (email, password) => {
    try {
      setLoading(true)
      const response = await api.post("/api/auth/login", {
        email,
        password,
      })

      const { accessToken } = response.data
      localStorage.setItem("token", accessToken)
      api.defaults.headers.common["Authorization"] = `Bearer ${accessToken}`

      await fetchCurrentUser() // Fetch user details after login
      toast.success("Login successful!")
      return true
    } catch (err) {
      console.error("Login failed:", err)
      const message = err.response?.data?.message || "Login failed. Please try again."
      setError(message)
      toast.error(message)
      return false
    } finally {
      setLoading(false)
    }
  }

  // Handle user registration
  const register = async (userData) => {
    try {
      setLoading(true)
      await api.post("/api/auth/register", userData)
      toast.success("Registration successful! Please check your email to verify your account.")
      return true
    } catch (err) {
      console.error("Registration failed:", err)
      const message = err.response?.data?.message || "Registration failed. Please try again."
      setError(message)
      toast.error(message)
      return false
    } finally {
      setLoading(false)
    }
  }

  // Handle user logout
  const logout = async () => {
    try {
      const token = localStorage.getItem("token")
      if (token) {
        await api.post("/api/user/logout")
      }
    } catch (err) {
      console.error("Logout error:", err)
    } finally {
      localStorage.removeItem("token")
      delete api.defaults.headers.common["Authorization"]
      setCurrentUser(null)
      toast.info("You have been logged out")
    }
  }

  // Handle forgot password
  const forgotPassword = async (email) => {
    try {
      setLoading(true)
      await api.post("/api/auth/password/resetlink", { email })
      toast.success("Password reset link has been sent to your email")
      return true
    } catch (err) {
      console.error("Forgot password error:", err)
      const message = err.response?.data?.message || "Failed to send reset link. Please try again."
      setError(message)
      toast.error(message)
      return false
    } finally {
      setLoading(false)
    }
  }

  const resetPassword = async (token, email, password, confirmPassword) => {
    try {
      setLoading(true)
      await api.post("/api/auth/password/reset", {
        token,
        email,
        password,
        confirmPassword,
      })
      toast.success("Password has been reset successfully")
      return true
    } catch (err) {
      console.error("Reset password error:", err)
      const message = err.response?.data?.message || "Failed to reset password. Please try again."
      setError(message)
      toast.error(message)
      return false
    } finally {
      setLoading(false)
    }
  }


  // Check if the current user is an admin
  const isAdmin = () => {
    return currentUser?.roles?.some((role) => role.name === "ROLE_ADMIN")
  }

  // Add a function to delete user's own account
  const deleteAccount = async () => {
    try {
      setLoading(true)
      // If backend needs email in the request
      await api.delete("/api/user/me", { data: { email: currentUser.email } })
      toast.success("Your account has been deleted successfully")
      logout()
      return true
    } catch (err) {
      console.error("Account deletion failed:", err)
      const message = err.response?.data?.message || "Failed to delete account. Please try again."
      setError(message)
      toast.error(message)
      return false
    } finally {
      setLoading(false)
    }
  }

  // Provide context values to be shared across components
  const value = {
    currentUser,
    setCurrentUser,
    loading,
    error,
    login,
    register,
    logout,
    forgotPassword,
    resetPassword,
    isAdmin,
    deleteAccount,
  }

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}
