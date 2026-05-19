package com.example.gallery_dt1

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.rememberAsyncImagePainter
import kotlinx.coroutines.launch


val textFont = FontFamily(Font(R.font.thebombsound_regular))
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GalleryApp()
        }
    }
}


@Preview(showBackground = true)
@Composable
fun GalleryApp(){
    var screen by remember {
        mutableStateOf("home")
    }
    var grid by remember { mutableIntStateOf(2) }

    if(screen == "home"){
        GalleryHome(
            selectLayout = { layout ->
                screen = "editor"
                grid = layout
            },
            goHome = {
                screen = "home"
            }
        )
    } else {
        GalleryEdit(grid = grid,
            goHome = {
                screen = "home"
            })
    }
}
@Composable
fun Title(goHome: () -> Unit,
          iconshow : Boolean) {
    Box(modifier = Modifier
        .fillMaxWidth()
        .height(50.dp)
        .background(
            Color.LightGray,
            RoundedCornerShape(10.dp)
        )
    )
    {
        Text(
            text = "GALLERY" ,
            fontFamily = textFont,
            modifier = Modifier
                .padding(start = 16.dp)
                .align(Alignment.CenterStart),
            color = Color.Black,
            fontSize = 34.sp,
        )
        if(iconshow) {
            IconButton(
                onClick = { goHome() },
                modifier = Modifier.align(Alignment.CenterEnd)
            ) {
                Icon(
                    imageVector = Icons.Default.Home,
                    contentDescription = null,
                    tint = Color.Black
                )
            }
        }
    }
}

@Composable
fun GalleryHome(selectLayout :(Int) -> Unit, goHome :() -> Unit) {
    Box(modifier = Modifier
        .fillMaxSize()
        .background(Color.Black),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .background(
                    Color.Black
                )
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            Title(
                goHome = goHome,
                iconshow = false
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                color = Color.White,
                fontSize = 40.sp,
                fontFamily = textFont,
                text = "CHOOSE LAYOUT"
            )

            Spacer(modifier = Modifier.height(16.dp))

            GridView(onSelect = selectLayout)
        }
    }
}
@Composable
fun GridBox(type : Int, previewimage: Int,onClick: () -> Unit){
    Column {

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .background(
                    Color.LightGray,
                    RoundedCornerShape(8.dp)
                ),
            contentAlignment = Alignment.CenterStart
        ) {
            Text(
                text = "  $type GRID",
                color = Color.Black,
                fontSize = 30.sp,
                fontFamily = textFont
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .background(
                    Color.LightGray,
                    RoundedCornerShape(20.dp)
                )
                .clickable {
                    onClick()
                }
        ) {
            Image(
                painter = painterResource(previewimage),
                contentDescription = null,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(
                        RoundedCornerShape(20.dp)
                    ),
                contentScale = ContentScale.Fit
            )
        }
    }
}
@Composable
fun GridView(onSelect: (Int) -> Unit) {
    LazyVerticalGrid(
        modifier = Modifier.fillMaxWidth(),
        columns = GridCells.Fixed(2),
        verticalArrangement = Arrangement.spacedBy(32.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item{
            GridBox(2, onClick = {
                onSelect(2)
            },
                previewimage = R.drawable.grid2)
        }

        item{
            GridBox(3, onClick = {
                onSelect(3)
            },
                previewimage = R.drawable.grid3)
        }

        item{
            GridBox(4, onClick = {
                onSelect(4)
            },
                previewimage = R.drawable.grid4)
        }

        item{
            GridBox(5, onClick = {
                onSelect(5)
            },
                previewimage = R.drawable.grid5)
        }
    }


}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GalleryEdit(grid: Int,  goHome :() -> Unit) {
    
    var spacing by remember {
        mutableFloatStateOf(2f)
    }

    var radius by remember {
        mutableFloatStateOf(20f)
    }

    val images = listOf(
        R.drawable.img1,
        R.drawable.img2,
        R.drawable.img3,
        R.drawable.img4,
        R.drawable.img5,
        R.drawable.img6,
        R.drawable.img7
    )
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val imageLayer = rememberGraphicsLayer()
    val captureImage = Modifier
        .clipToBounds()
        .drawWithContent {
            imageLayer.record {
                this@drawWithContent.drawContent()
            }
            drawLayer(imageLayer)
        }
    Log.d("TEST","HI")

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .verticalScroll(
                rememberScrollState()
            )
    ) {

        Column(
            modifier = Modifier
                .padding(16.dp)

        ) {
            Spacer(modifier = Modifier.height(16.dp))

            Title(
                goHome = goHome,
                iconshow = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                color = Color.White,
                fontSize = 40.sp,
                fontFamily = textFont,
                text = "CUSTOM EDITOR"
            )

            Spacer(modifier = Modifier.height(20.dp))

            when(grid) {

                2 -> {
                    TwoImage(spacing = spacing,
                        images = images,
                        radius = radius,
                        modifier = captureImage)
                }
                3 -> {
                    ThreeImage(spacing = spacing,
                        images = images,
                        radius = radius,
                        modifier = captureImage)
                }
                4 -> {
                    FourImage(spacing = spacing,
                        images = images,
                        radius = radius,
                        modifier = captureImage)
                }
                5 -> {
                    FiveImage(
                        spacing = spacing,
                        images = images,
                        radius = radius,
                        modifier = captureImage)
                }
            }
            Spacer(modifier = Modifier.height(30.dp))


            //OPTIONS
            Box(modifier = Modifier
                .width(150.dp)
                .height(30.dp)
                .background(
                    Color.LightGray,
                    RoundedCornerShape(10.dp)
                ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "RADIUS : ${radius.toInt()}",
                    color = Color.Black,
                    fontFamily = textFont,
                    fontSize = 25.sp
                )
            }
            Slider(
                value = radius,
                onValueChange = {
                    radius = it
                },
                valueRange = 0f..50f
            )

            Spacer(modifier = Modifier.height(20.dp))

            Box(modifier = Modifier
                .width(150.dp)
                .height(30.dp)
                .background(
                    Color.LightGray,
                    RoundedCornerShape(10.dp)
                ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "SPACING : ${spacing.toInt()}",
                    fontFamily = textFont,
                    color = Color.Black,
                    fontSize = 25.sp
                )
            }
            Slider(
                value = spacing,
                onValueChange = {
                    spacing = it
                },
                valueRange = 0f..40f
            )

            Spacer(modifier = Modifier.height(30.dp))
            Box(modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                //.padding(5.dp)
                .background(
                    Color.LightGray,
                    RoundedCornerShape(10.dp)
                ),
                contentAlignment = Alignment.Center
            ) {
                Button(
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Black, // Background color
                        contentColor = Color.White    // Text/Icon color
                    ),
                    onClick = {coroutineScope.launch {
                        // Captures everything computed inside the passed down modifier boundaries
                        val bitmap = imageLayer.toImageBitmap().asAndroidBitmap()
                        saveBitmapToGallery(context, bitmap)
                    }}
                ) {
                    Text(
                        fontFamily = textFont,
                        text = "SAVE",
                        fontSize = 30.sp
                    )
                }
            }
        }
    }
}

@Composable
fun ImageView(
    image : Int,
    modifier : Modifier = Modifier,
    //onClick : () -> Unit,
    images : List<Int>
    ) {
    var imguri by remember { mutableStateOf<Uri?>(null) }
    var img by remember {mutableIntStateOf(image)}
    var pick by remember {mutableStateOf(false)}
    var scale by remember { mutableFloatStateOf(1f) }
    var rot by remember { mutableFloatStateOf(0f) }
    var moveX by remember { mutableFloatStateOf(0f) }
    var moveY by remember { mutableFloatStateOf(0f) }

    val pickMedia = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ){ uri ->
        // This callback runs when the user selects an image
        if (uri != null) {
            imguri = uri
            pick = false
        }
    }

    val src: Any = if (imguri != null) imguri!! else img

    Box(
        modifier = modifier
            .fillMaxHeight()
            .clickable {
                pick=true
            }
            .clipToBounds()
    ) {

        Image(
            painter = rememberAsyncImagePainter(
                src
            ),
            contentDescription = null,
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit)
                {
                    detectTransformGestures {
                            centroid, pan, zoom, rotation ->
                        scale*=zoom
                        rot+=rotation
                        moveX+=pan.x
                        moveY+=pan.y
                    }
                }
                .graphicsLayer {
                    scaleX=scale
                    scaleY=scale
                    rotationZ=rot
                    translationX=moveX
                    translationY=moveY
                },
            contentScale = ContentScale.Crop
        )
    }
    if(pick){
        AlertDialog(
            onDismissRequest = {
                pick = false
            },
            confirmButton = { },
            text = {
                androidx.compose.foundation.layout.Column {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3)
                    ) {
                        items(images) { imageRes ->
                            Image(
                                painter = painterResource(imageRes),

                                contentDescription = null,

                                modifier = Modifier
                                    .size(100.dp)
                                    .padding(4.dp)
                                    .clickable {
                                        img = imageRes
                                        pick = false
                                    },
                                contentScale = ContentScale.Crop
                            )
                        }
                    }
                    Button(
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.Black, // Background color
                            contentColor = Color.White    // Text/Icon color
                        ),
                        onClick = {
                            pickMedia.launch(
                                PickVisualMediaRequest(
                                    ActivityResultContracts.PickVisualMedia.ImageOnly
                                )
                            )
                        })
                    {
                        Text(
                            text = "Import from Gallery",
                            fontFamily = textFont
                        )
                    }
                }
            }
        )
    }
}
@Composable
fun TwoImage(spacing: Float,
             radius: Float,
             images: List<Int>,
             modifier: Modifier = Modifier){

    var leftImage by remember {
        mutableIntStateOf(0)
    }

    var rightImage by remember {
        mutableIntStateOf(1)
    }
    
    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clip(
                RoundedCornerShape(radius.dp)
            )
            .background(Color.White)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f),

            horizontalArrangement =
                Arrangement.spacedBy(spacing.dp)
        ) {

            //LEFT
            ImageView(
                image = images[leftImage],
                modifier = Modifier.weight(1f),
                images = images
            )

            //RIGHT
            ImageView(
                image = images[rightImage],
                modifier = Modifier.weight(1f),
                images = images
            )
        }
    }
}
@Composable
fun ThreeImage(spacing: Float,
               radius: Float,
               images: List<Int>,
               modifier: Modifier= Modifier){

    var leftImage by remember {
        mutableIntStateOf(0)
    }
    var rightUpImage by remember {
        mutableIntStateOf(1)
    }
    var rightDownImage by remember {
        mutableIntStateOf(2)
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clip(
                RoundedCornerShape(radius.dp)
            )
            .background(Color.White)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize(),

            horizontalArrangement =
                Arrangement.spacedBy(spacing.dp)
        ) {
            ImageView(
                image = images[leftImage],
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                images = images
            )

            Column(
                modifier=Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {

                ImageView(
                    image = images[rightUpImage],
                    modifier = Modifier.weight(1f),
                    images = images
                )

                Spacer(modifier = Modifier.height(spacing.dp))

                ImageView(
                    image = images[rightDownImage],
                    modifier = Modifier.weight(1f),
                    images = images
                )
            }
        }
    }
}
@Composable
fun FourImage(spacing: Float,
              radius: Float,
              images: List<Int>,
              modifier: Modifier= Modifier){
    var luImage by remember {
        mutableIntStateOf(0)
    }
    var ldImage by remember {
        mutableIntStateOf(1)
    }
    var ruImage by remember {
        mutableIntStateOf(2)
    }
    var rdImage by remember {
        mutableIntStateOf(3)
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clip(
                RoundedCornerShape(radius.dp)
            )
            .background(Color.White)
    ) {
        Column() {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),

                horizontalArrangement =
                    Arrangement.spacedBy(spacing.dp)
            ) {
                ImageView(
                    image = images[luImage],
                    modifier = Modifier.weight(1f),
                    images = images
                )

                ImageView(
                    image = images[ldImage],
                    modifier = Modifier.weight(1f),
                    images = images
                )
            }

            Spacer(modifier = Modifier.height(spacing.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),

                horizontalArrangement =
                    Arrangement.spacedBy(spacing.dp)
            ) {

                ImageView(
                    image = images[ruImage],
                    modifier = Modifier.weight(1f),
                    images = images
                )

                ImageView(
                    image = images[rdImage],
                    modifier = Modifier.weight(1f),
                    images = images
                )
            }
        }
    }
}
@Composable
fun FiveImage(spacing: Float,
              radius: Float,
              images: List<Int>,
              modifier: Modifier= Modifier){
    var luImage by remember {
        mutableIntStateOf(0)
    }
    var lmImage by remember {
        mutableIntStateOf(4)
    }
    var ldImage by remember {
        mutableIntStateOf(1)
    }
    var ruImage by remember {
        mutableIntStateOf(2)
    }
    var rdImage by remember {
        mutableIntStateOf(3)
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clip(
                RoundedCornerShape(radius.dp)
            )
            .background(Color.White)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize(),

            horizontalArrangement =
                Arrangement.spacedBy(spacing.dp)
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                ImageView(
                    image = images[luImage],
                    modifier = Modifier.weight(1f),
                    images = images
                )

                Spacer(modifier = Modifier.height(spacing.dp))

                ImageView(
                    image = images[lmImage],
                    modifier = Modifier.weight(1f),
                    images = images
                )
                Spacer(modifier = Modifier.height(spacing.dp))

                ImageView(
                    image = images[ldImage],
                    modifier = Modifier.weight(1f),
                    images = images
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                ImageView(
                    image = images[ruImage],
                    modifier = Modifier.weight(1f),
                    images = images
                )

                Spacer(modifier = Modifier.height(spacing.dp))

                ImageView(
                    image = images[rdImage],
                    modifier = Modifier.weight(1f),
                    images = images
                )
            }
        }
    }
}

fun saveBitmapToGallery(
    context: Context,
    bitmap: Bitmap
) : Uri
{
    //Log.d("TEST","Entered Export zone")
    var imgURI : Uri
    val contentValues = ContentValues()
    contentValues.put(MediaStore.Images.Media.DISPLAY_NAME,"Collage_${System.currentTimeMillis()}.png")
    contentValues.put(MediaStore.Images.Media.MIME_TYPE,"image/png")
    if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q){
        imgURI = MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
        contentValues.put(MediaStore.Images.Media.RELATIVE_PATH,"Pictures/AndroidApps")
        contentValues.put(MediaStore.Images.Media.IS_PENDING,1)
    }
    else{
        imgURI = MediaStore.Images.Media.EXTERNAL_CONTENT_URI
    }

    imgURI = context.contentResolver.insert(imgURI,contentValues)!!

    val opStream = context.contentResolver.openOutputStream(imgURI)
    if(opStream != null){
        bitmap.compress(Bitmap.CompressFormat.PNG,100,opStream)
    }
    opStream?.close()

    if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q){
        contentValues.clear()
        contentValues.put(MediaStore.Images.Media.IS_PENDING,0)
        context.contentResolver.update(imgURI,contentValues,null,null)
    }
    Toast.makeText(context, "Saved to Gallery!", Toast.LENGTH_SHORT).show()
    return imgURI
}