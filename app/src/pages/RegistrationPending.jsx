import { Link } from 'react-router-dom';


function RegistrationPending() {

    return (
        <div className="container">
            <h1>Thank you for registering with BrokerX+</h1>
            <p>Your account has been created and is currently <strong>PENDING</strong>.</p>
            <p>
                Please check your email's <b>spam folder</b> for a verification link.
                Once verified, your account will be activated and you'll be able to log in.
            </p>
            <hr />
            <p><Link to={'/'}>Return to homepage</Link></p>
        </div>
    )
}

export default RegistrationPending
