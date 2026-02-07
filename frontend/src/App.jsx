import { Button, Box } from "@mui/material";
import { useContext, useEffect, useState } from "react";
import { setCredentials } from "./store/authSlice";
import { AuthContext } from "react-oauth2-code-pkce";
import ActivityDetail from "./components/ActivityDetail.jsx";
import ActivityList from "./components/ActivityList.jsx";
import { useDispatch } from "react-redux";
import {
  BrowserRouter as Router,
  Navigate,
  Route,
  Routes,
  useLocation,
  replace,
} from "react-router";
import ActivityForm from "./components/ActivityForm";

const ActivitiesPage = () => {
  <Box component="section" sx={{ p: 2, border: "1px dashed grey" }}>
    <ActivityForm onActivitiesAdded={() => window.location.reload} />
    <ActivityList />
  </Box>;
};
function App() {
  const { token, tokenData, logIn, logOut, isAuthenticated } =
    useContext(AuthContext);
  const dispatch = useDispatch();
  const [authReady, setAuthReady] = useState(false);
  useEffect(() => {
    if (token) {
      dispatch(setCredentials({ token, user: tokenData }));
    }
  }, [token, tokenData, dispatch]);
  return (
    <>
      <Router>
        {!token ? (
          <Button
            variant="contained"
            color="#dc004e"
            onClick={() => {
              logIn();
            }}
          >
            Login
          </Button>
        ) : (
          <Box component="section" sx={{ p: 2, border: "1px dashed grey" }}>
            T
            <Routes>
              <Route path="/activities" element={<ActivitiesPage />} />
              <Route path="/activities/:id" element={<ActivityDetail />} />
              <Route
                path="/"
                element={
                  token ? (
                    <Navigate to="/activities" replace />
                  ) : (
                    <div>Welcome ! Please Login!!</div>
                  )
                }
              />
            </Routes>
          </Box>
        )}
      </Router>
    </>
  );
}

export default App;
