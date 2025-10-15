import { Link } from 'react-router-dom';

function Landing() {

    return (
        <div className="container">
            <h1>Welcome to BrokerX</h1>
            <p>Your online trading platform.</p>

            <div>
                <Link to={'/login'}>Login</Link><br />
                <Link to={'/register'}>Register</Link>
            </div >
        </div>
    )
}

export default Landing
