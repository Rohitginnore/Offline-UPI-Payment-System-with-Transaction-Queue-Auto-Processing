const express = require("express");
const cors = require("cors");
const { exec } = require("child_process");
 const path = require("path");
const { stdout } = require("process");
const app = express();



  app.use(cors());
  app.use(express.json());
 app.use(express.urlencoded({extended: true}));

  app.use(express.static(path.join(__dirname,"../Frontend/public")));

  const JAVA_PATH = "C:/Users/ginno/IdeaProjects/OfflineUPI/src";


  app.get("/", (req, res)=>{
     res.sendFile(path.join(__dirname,"../Frontend/public/login.html"))
   })


   
   app.get("/dashboard", (req, res)=>{
       res.sendFile(path.join(__dirname,"../Frontend/public/dashboard.html"));
   })

 
   app.get("/balance", (req, res)=>{
         let {upiId} = req.query;

      exec(`cd /d "${JAVA_PATH}" && java Main balance ${upiId}`, (err, stdout)=> {
        
    //      console.log("STDOUT:", stdout);
    // console.log("STDERR:", stderr); // 🔥 ye add karo
        
        if(err){
                console.log(err);
                return res.send("0");
             }
             res.send(stdout.trim());
        })
   })


  app.get("/toggle", (req, res)=>{
      exec(`cd /d "${JAVA_PATH}" && java Main toggle`,(err, stdout, stderr)=>{
            if(err){
              console.log(err);
             return res.send("ERROR")
      
            }
               res.send(stdout.trim());
          })
  })

  app.get("/status", (req, res)=>{
      exec(`cd /d "${JAVA_PATH}" && java Main status`,(err, stdout, stderr)=>{
             console.log(stderr);
                 
        
        if(err){
              console.log(err);
             return res.send("ERROR")
      
            }
               res.send(stdout.trim());
          })
  })


  app.get("/history",(req, res)=>{
      let upi = req.query.upi;
      exec(`cd /d "${JAVA_PATH}" && java Main history ${upi}`, (err, stdout, stderr)=>{
        if(err){
                console.log(err);
                return res.send("ERROR");
            }

            res.send(stdout.trim());
        });
  })


  app.post("/login",(req, res)=>{
      let {upiId, pin} = req.body;

      const safeupiId = upiId.trim();
      const safepin = pin.trim();

       exec(`cd /d "${JAVA_PATH}" && java Main login ${safeupiId} ${safepin}`, (err, stdout, stderr)=> {
             if(err){
                console.log(err);
                return res.send("ERROR");
             }
             res.send(stdout.trim());
        })
  })

   app.post("/signup", (req, res)=>{
       let {name, balance, pin} = req.body;
      
    exec(
  `cd /d "${JAVA_PATH}" && java Main signup ${name} ${balance} ${pin}`,
  (err, stdout, stderr) => {
    if (err) {
      console.log("ERROR:", err);
      console.log("STDERR:", stderr);
      return res.send("FAIL");
    }

    res.send(stdout.trim());
  }
);
   })


   app.post("/send",(req, res)=>{
      let {fromUpi, toUpi, amount, pin} = req.body;
    exec(
  `cd /d "${JAVA_PATH}" && java Main send ${fromUpi} ${toUpi} ${amount} ${pin}`,
  (err, stdout) => {
    if (err) {
       console.log(err);
      return res.send("ERROR");
    }

    res.send(stdout.trim());
  }
);

   })


 app.listen(8080, ()=>{
    console.log("Port address is running");    
});

