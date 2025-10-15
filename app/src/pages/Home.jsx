
function Home() {
    const first = "First";
    const last = "Last";

    return (
        <div className="container">
            <h1>Welcome to BrokerX</h1>
            <p>Your online trading platform.</p>

            <div>
                <p>
                    Hello, <span>{first}</span> <span>{last}</span>!
                </p>
                <p>
                    Your balance: <span>{balance.toFixed(2)}</span> $
                </p>
            </div>

            <div>
                <Link to="/deposit">Deposit Funds</Link>
            </div>
        </div>
    )
}

export default Home
