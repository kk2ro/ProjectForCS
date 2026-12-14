let currentBalance = 0.0;

async function callJava(url){
    const message = document.getElementById("message");
    try{
        const res = await fetch(url);
        if(!res.ok) throw new Error("server: " + res.status);
        const data = await res.json();
        showState(data);
    } catch(err){
        console.error(err);
        if(message) message.textContent = "could not reach the server";
    }
}

function showState(data){
    currentBalance = data.balance;

    const balance = document.getElementById("balance");
    const intox = document.getElementById("intoxication");
    const intoxBar = document.getElementById("intoxBar");
    const message = document.getElementById("message");

    if(balance) balance.textContent = Number(data.balance).toLocaleString('en-US', {minimumFractionDigits: 2, maximumIntegerDigits:2});
    if(intox) intox.textContent = Math.round(data.intoxication);
    if(intoxBar) intoxBar.style.width = Math.min(100, data.intoxication) + "%";
    if(message) message.textContent = data.message; 
}

function betValue(){
    return document.getElementById("betAmount").value;
}

function setBet(amount){
    document.getElementById("betAmount").value = amount;
}

function maxBet(){
    document.getElementById("betAmount").value = Math.floor(currentBalance * 100) / 100; 
}

function deposit() {
    const amount = document.getElementById("depositAmount").value;
    callJava('/api/deposit?amount=' + encodeURIComponent(amount));
}

function drink(name){
    callJava('/api/drink?name=' + encodeURIComponent(name));
}

function playCoinFlip(choice) {
    callJava('/api/coinflip?bet=' + encodeURIComponent(betValue()) + '&choice=' + choice);
}

function diceRoll(choice) {
    callJava('/api/dice?bet=' + encodeURIComponent(betValue()) + '&choice=' + choice);
}

function playRoulette(choice) {
    callJava('/api/roulette?bet=' + encodeURIComponent(betValue()) + '&choice=' + choice);
}

callJava('/api/state');