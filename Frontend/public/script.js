
const BASE_URL = "http://localhost:8080";
document.addEventListener("DOMContentLoaded",()=>{
  
  let signupBtn = document.getElementById("signupBtn");
  if(signupBtn) {
    signupBtn.addEventListener("click", signup);
  }
  
  let loginBtn = document.getElementById("loginBtn");
  if(loginBtn){
    loginBtn.addEventListener("click", login);
  }
  
  let logoutBtn = document.getElementById("logoutBtn");
  if(logoutBtn){
    logoutBtn.addEventListener("click",logout);
  }
  
  if(document.getElementById('welcome')){
    dashboard();
  }
  
  let sendMoneyBtn = document.getElementById("sendMoneyBtn");
  
  if(sendMoneyBtn){
    sendMoneyBtn.addEventListener("click", sendMoney);
  }
  
  let togBtn = document.getElementById("toggleInternetBtn");
  if(togBtn){
       loadInternetstatus();
      togBtn.addEventListener("click", toggle);
     }
    
})


  async function login() {
       let upiId = document.getElementById("upiId").value.trim().toLowerCase();;
       let pin = document.getElementById("pin").value;

       let res = await fetch("http://localhost:8080/login",{
          method: "POST",
           headers: { 
            "Content-Type": "application/json" 
        },
          body: JSON.stringify({upiId,pin})
       });

       let data = await res.text();

         let msg = document.getElementById("msg"); 
       if(data.includes("SUCCESS")){
      msg.className = "success";
        msg.innerText = "✅ Login Successful";

          localStorage.setItem("user", upiId);
            setTimeout(()=>{
                window.location.href = "dashboard.html";
            }, 1000)
       } else {
        msg.className = "error";
        msg.innerText = "❌ Login Failed";
    }

  }


 

    function dashboard(){
         let user = localStorage.getItem("user");
         
         if(!user){
            window.location.href = BASE_URL+"/";
                return;
         }

       document.getElementById("welcome").innerText = "👋 Welcome " + user;

    getBalance(user);

    }

    function logout(){
          localStorage.removeItem("user");
          window.location.href = BASE_URL+"/";
    }
     


     async function signup() {
       let name = document.getElementById("name").value.trim();
       let balance = document.getElementById("balance").value;
       let pin = document.getElementById("pin").value;

          let res = await fetch("http://localhost:8080/signup",{
          method: "POST",
           headers: { 
            "Content-Type": "application/json" 
        },
          body: JSON.stringify({name,balance,pin})
       });
 
       let data = await res.text();
  
 let msg = document.getElementById("msg"); 
  if(data.trim() === "SUCCESS"){
    msg.innerText =  `✅ Account Created! your upiId: ${name}@upi`;
       alert("🎉 Your UPI ID is: " + name+"@upi");
     
     setTimeout(()=>{
         window.location.href = BASE_URL+"/";
     }, 1000);
  }  else{
      msg.innerText = "❌ Failed to create account";
  }
}
    

    async function getBalance(upiId) {
       let res = await fetch(BASE_URL+"/balance?upiId="+upiId);

       let data = await res.text();
      
      let balance  = document.getElementById("balance");
        
      balance.innerText =  "💰 Balance: ₹" + data;
      
    }


     function goBack(){
           window.location.href = BASE_URL+"/dashboard"
     }




  async function sendMoney() {

    let fromUpi = localStorage.getItem("user");
    let toUpi = document.getElementById("toUpi").value.toLowerCase().trim();
    let amount = document.getElementById("amount").value.trim();
    let pin = document.getElementById("pin").value.toLowerCase().trim();

    let res = await fetch(BASE_URL + "/send", {
        method: "POST",
        headers: { 
            "Content-Type": "application/json" 
        },
        body: JSON.stringify({ fromUpi, toUpi, amount, pin })
    });

    let msg = document.getElementById("msg");
    let data = await res.text();

    console.log("RAW:", data); // 🔥 debug

    let json;
    try {
        json = JSON.parse(data);
    } catch {
        json = null;
    }

    // ✅ SUCCESS
    if(json && json.status === "SUCCESS"){
        msg.innerText = "✅ Money Sent!";
        localStorage.setItem("receiptData", JSON.stringify(json));

        setTimeout(() => {
            window.location.href = BASE_URL + "/receipt.html";
        }, 1000);
    }

    // 🟡 PENDING
    else if(json && json.status === "PENDING"){
        msg.innerText = "🟡 Saved Offline";
    }

    // ❌ FAIL
    else if(json && json.status === "FAIL"){
        msg.innerText = "❌ Failed";
    }

    // ❗ fallback (important)
    else{
        msg.innerText = "⚠️ Unexpected response";
        console.log("Invalid JSON:", data);
    }
}


   function goToSend(){
       window.location.href = BASE_URL+"/send.html";
   }


async function toggle() {
    let togBtn = document.getElementById("toggleInternetBtn");

    togBtn.disabled = true;
    let originalText = togBtn.innerText;
    togBtn.innerText = "🌐 Processing...";

    try {
        let res = await fetch(BASE_URL + "/toggle");
        let data = await res.text();

        console.log("RAW:", data);

        let json;
        try {
            json = JSON.parse(data);
        } catch {
            console.log("Invalid JSON");
            return;
        }

        // 🔥 STATUS UI
        if (json.status === "ON") {
            togBtn.innerText = "🌐 Internet: ON";
            togBtn.style.backgroundColor = "green";
        } else {
            togBtn.innerText = "🌐 Internet: OFF";
            togBtn.style.backgroundColor = "gray";
        }

        // 🔥 IMPORTANT: pending processed check
        if (json.status === "ON" && json.transactions && json.transactions.length > 0) {

            console.log("Processed transactions:", json.transactions);

            // 🔥 पूरे list save करो
            localStorage.setItem("receiptData", JSON.stringify(json.transactions));

            // 🔥 redirect
            setTimeout(() => {
                window.location.href = "receipt.html";
            }, 1000);
        }

    } catch (err) {
        console.error("Error toggling internet:", err);
        togBtn.innerText = "🌐 Connection Error";
    } finally {
        togBtn.disabled = false;
    }
}








//    async function toggle() {
//     //  console.log("clicked");
     

//      let res = await fetch(BASE_URL+"/toggle");

//      let data  = await res.text();

//      let togBtn = document.getElementById("toggleInternetBtn");

     
//      let parts = data.split(":");
//      let status = parts[0];
//      let count = parseInt(parts[1] || "0");
     
//      togBtn.innerText = "🌐 Internet: " + status;
// if (status === "ON") {
//         togBtn.style.background = "green";
//         if (count > 0) {
//             alert(`✅ ${count} pending transaction(s) completed`);
//             // Balance update karne ke liye dashboard reload karein
//             location.reload(); 
//         } else {
//     togBtn.style.background = "gray";
// }
// }
//    }


   async function loadInternetstatus() {

     let res = await fetch(BASE_URL+"/status");

     let data  = await res.text();

     let togBtn = document.getElementById("toggleInternetBtn");

        // if(!togBtn)return;
     
        togBtn.innerText = "🌐 Internet: " + data;
        if(data === "ON"){
    togBtn.style.background = "green";
} else {
    togBtn.style.background = "gray";
      }            
 }


    function renderHistory(transactions){
         let container = document.getElementById("historyContainer");

    if(!container){
        console.log("historyContainer not found on this page");
        return; // 🔥 दूसरे pages पर crash नहीं होगा
    }

    container.innerHTML = "<h2>📜 Transaction History</h2>";

    if(!transactions || transactions.length === 0){
        container.innerHTML += "<p>No transactions yet</p>";
        return;
    }
  
             transactions.forEach(t => {
                  
        let type = t.from === localStorage.getItem("user") 
            ? "Sent" 
            : "Received";
        let status = t.status.toLowerCase();
        container.innerHTML += `
        <div class="history-card ${t.status.toLowerCase()}">

            <b>${type}</b>
   <p style="font-weight:bold; color:#000;">₹${t.amount}</p>
       <p>${t.from} → ${t.to}</p>
           <p>${t.time ? formatTime(t.time) : "N/A"}</p>

            <span class="badge1 ${status}">
                ${status}
            </span>

        </div>
        `;
    });

    }


  async function loadHistory() {
    try {
         console.log("CLICKED");
   let user = localStorage.getItem("user").toLowerCase().trim();
        console.log("USER:", localStorage.getItem("user"));

if(!user){
    console.log("❌ User not found in localStorage");
    return;
}   
user = user.toLowerCase().trim();
        let res = await fetch(BASE_URL+"/history?upi="+user);
        let data = await res.text();
        let json = JSON.parse(data);
   
         renderHistory(json.transactions);
        
    } catch (err) {
          console.log("ERROR:", err);
    }
  }


    function goHistory(){
        window.location.href = "history.html";
    }


    function formatTime(dateString){
    let date = new Date(dateString);

    return date.toLocaleString("en-IN", {
        day: "2-digit",
        month: "short",
        year: "numeric",
        hour: "2-digit",
        minute: "2-digit",
        hour12: true
    });
}