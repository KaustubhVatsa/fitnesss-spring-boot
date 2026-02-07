import { accordionActionsClasses, Box } from "@mui/material";

const handleSubmit = async(e)=>{
   e.preventDefault();
   try{
      await addActivity(activity);
      onActivityAdded();
      setActivity({type: "RUNNING" , duration: '' , caloriesBurned: ''});
   }catch(error){

   }
}
const ActivityForm = () => {
  return (
   <Box component="form" onSubmit={handleSubmit} sx={{ mb:4 }}>
      This Box renders as an HTML section element.
    </Box>
  )
};
export default ActivityForm;
